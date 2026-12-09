/// Independent implementation of the lateral-episode method documented by Chop Torch.
#[derive(Default)]
pub struct Detector {
    pub reason: i32,
    pub horizontal: f32,
    pub(crate) count: i32,
    episode_sign: i8,
    episode_start: i64,
    qualified: bool,
    previous_sign: i8,
    last_active: i64,
    cluster_start: i64,
    fired: bool,
    cooldown_end: i64,
    last: i64,
}

impl Detector {
    pub fn sample(&mut self, t: i64, a: [f32; 3], _spin: f32, threshold: f32, goal: i32) -> bool {
        if t <= self.last || t - self.last > 120 || !a[0].is_finite() {
            *self = Self {
                last: t,
                reason: 2,
                ..Self::default()
            };
            return false;
        }
        self.last = t;
        self.horizontal = a[0].abs();
        let limit = (threshold * 3.75).clamp(15., 45.);
        if t - self.last_active > 350 {
            self.previous_sign = 0;
            self.count = 0;
            self.fired = false;
        }
        if self.horizontal < limit {
            self.episode_sign = 0;
            self.reason = 3;
            return false;
        }
        self.last_active = t;
        let sign = if a[0] > 0. { 1 } else { -1 };
        if self.episode_sign != sign {
            self.episode_sign = sign;
            self.episode_start = t;
            self.qualified = false;
        }
        if self.fired || t < self.cooldown_end {
            self.reason = 6;
            return false;
        }
        if self.qualified || t - self.episode_start < 20 {
            self.reason = 8;
            return false;
        }
        self.qualified = true;
        if self.previous_sign == 0 || t - self.cluster_start > 1200 {
            self.cluster_start = t;
            self.count = 0;
        } else if self.previous_sign != sign {
            self.count += 1;
        }
        self.previous_sign = sign;
        self.reason = if self.count > 0 { 9 } else { 12 };
        if self.count < goal {
            return false;
        }
        self.cooldown_end = t + 750;
        self.fired = true;
        self.reason = 10;
        true
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    fn pulse(d: &mut Detector, start: i64, x: f32, goal: i32) -> usize {
        (0..4)
            .map(|i| usize::from(d.sample(start + i * 10, [x, 0., 0.], 12., 8., goal)))
            .sum()
    }
    #[test]
    fn alternating_only() {
        let mut d = Detector::default();
        assert_eq!(pulse(&mut d, 10, 40., 2) + pulse(&mut d, 80, 40., 2), 0);
        assert_eq!(pulse(&mut d, 150, -40., 2), 0);
        assert_eq!(pulse(&mut d, 220, 40., 2), 1);
        assert_eq!(pulse(&mut d, 290, -40., 2), 0);
    }
    #[test]
    fn three_reversals() {
        let mut d = Detector::default();
        for (i, x) in [40., -40., 40., -40.].into_iter().enumerate() {
            assert_eq!(pulse(&mut d, 10 + i as i64 * 60, x, 3), usize::from(i == 3));
        }
    }
    #[test]
    fn walk_and_spikes() {
        let mut d = Detector::default();
        for i in 1..80 {
            let x = if i % 5 == 0 { 40. } else { 4. };
            assert!(!d.sample(i * 10, [x, 45., -55.], 0., 4., 2));
        }
    }
}
