use mwako::Detector;
use std::{env, error::Error, process::Command};

fn main() -> Result<(), Box<dyn Error>> {
    let mut args = env::args().skip(1);
    let file = args
        .next()
        .ok_or("usage: mwako-replay FILE [expected-hits] [threshold]")?;
    let expected = args.next().map(|s| s.parse::<usize>()).transpose()?;
    let override_threshold = args.next().map(|s| s.parse::<f32>()).transpose()?;
    let data = Command::new(if cfg!(windows) { "python" } else { "python3" })
        .args(["-c", include_str!("../import.py"), &file])
        .output()?;
    if !data.status.success() {
        return Err(String::from_utf8_lossy(&data.stderr).into_owned().into());
    }
    let text = String::from_utf8(data.stdout)?;
    let mut lines = text.lines();
    let mut meta = lines.next().ok_or("missing header")?.split_whitespace();
    let threshold = override_threshold.unwrap_or(meta.next().ok_or("threshold")?.parse()?);
    let goal = meta.next().ok_or("goal")?.parse()?;
    let proximity_limit: f32 = meta.next().ok_or("proximity")?.parse()?;
    let mut detector = Detector::default();
    let (mut spin, mut near) = (0., false);
    let (mut hits, mut differences, mut samples) = (0, 0, 0);
    let mut reasons = [0usize; 16];
    for line in lines {
        let fields: Vec<_> = line.split_whitespace().collect();
        let [kind, ns, x, y, z, recorded] = fields[..] else {
            return Err("invalid event".into());
        };
        let a: [f32; 3] = [x.parse()?, y.parse()?, z.parse()?];
        match kind {
            "4" => spin = (a[0] * a[0] + a[1] * a[1] + a[2] * a[2]).sqrt(),
            "8" => {
                near = a[0] < proximity_limit;
                if near {
                    detector = Detector::default();
                }
            }
            "1" => {
                samples += 1;
                let reason = if near {
                    15
                } else {
                    hits +=
                        detector.sample(ns.parse::<i64>()? / 1_000_000, a, spin, threshold, goal)
                            as usize;
                    detector.reason
                };
                reasons[reason as usize] += 1;
                if reason != recorded.parse::<i32>()? {
                    differences += 1;
                    if differences <= 10 {
                        println!("{ns} ns: recorded={recorded} replay={reason}");
                    }
                }
            }
            _ => {}
        }
    }
    println!("samples={samples} hits={hits} differing_decisions={differences} reasons={reasons:?}");
    if samples == 0 || expected.is_some_and(|n| n != hits) {
        return Err("regression expectation failed / empty accelerometer trace".into());
    }
    Ok(())
}
