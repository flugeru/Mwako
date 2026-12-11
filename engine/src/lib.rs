mod lateral;
pub use lateral::Detector;
use std::sync::Mutex;
static ENGINE: Mutex<Option<Detector>> = Mutex::new(None);
static LAB: Mutex<Option<Detector>> = Mutex::new(None);
#[no_mangle]
pub extern "system" fn Java_com_flugel_mwako_Lab_reset(_: usize, _: usize) {
    *LAB.lock().unwrap() = None;
}
#[no_mangle]
pub extern "system" fn Java_com_flugel_mwako_Lab_step(
    _: usize,
    _: usize,
    t: i64,
    x: f32,
    y: f32,
    z: f32,
    spin: f32,
    threshold: f32,
    goal: i32,
) -> i32 {
    let mut guard = LAB.lock().unwrap();
    let d = guard.get_or_insert_with(Detector::default);
    d.sample(
        t,
        [x, y, z],
        spin,
        threshold.clamp(4., 16.),
        goal.clamp(2, 3),
    );
    d.reason
}
#[no_mangle]
pub extern "system" fn Java_com_flugel_mwako_Lab_metric(_: usize, _: usize, index: i32) -> f32 {
    let guard = LAB.lock().unwrap();
    let Some(d) = guard.as_ref() else { return 0. };
    match index {
        0 => d.horizontal,
        2 => d.count as f32,
        3 => 1.,
        _ => 0.,
    }
}
#[no_mangle]
pub extern "system" fn Java_com_flugel_mwako_Motion_reset(_: usize, _: usize) {
    *ENGINE.lock().unwrap() = None;
}
#[no_mangle]
pub extern "system" fn Java_com_flugel_mwako_Motion_feed(
    _: usize,
    _: usize,
    t: i64,
    x: f32,
    y: f32,
    z: f32,
    spin: f32,
    threshold: f32,
    goal: i32,
) -> u8 {
    ENGINE
        .lock()
        .unwrap()
        .get_or_insert_with(Detector::default)
        .sample(
            t,
            [x, y, z],
            spin,
            threshold.clamp(4., 16.),
            goal.clamp(2, 3),
        ) as u8
}
