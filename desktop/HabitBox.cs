using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Text;
using System.IO;
using System.Linq;
using System.Web.Script.Serialization;
using System.Windows.Forms;

namespace SimpleHabitTracker
{
    public class HabitEntry
    {
        public int Id { get; set; }
        public string Title { get; set; }
        public bool IsWeeklyTask { get; set; }
        public string PermanentNote { get; set; }
        public Dictionary<string, string> WeekdayNotes { get; set; }
        public Dictionary<string, string> DateNotes { get; set; }
        public Dictionary<string, bool> Checks { get; set; }

        public HabitEntry()
        {
            PermanentNote = "";
            WeekdayNotes = new Dictionary<string, string>();
            DateNotes = new Dictionary<string, string>();
            Checks = new Dictionary<string, bool>();
        }

        public bool IsChecked(DateTime d)
        {
            string key = d.ToString("yyyy-MM-dd");
            bool val;
            return Checks.TryGetValue(key, out val) && val;
        }

        public void Toggle(DateTime d)
        {
            string key = d.ToString("yyyy-MM-dd");
            if (IsChecked(d)) Checks.Remove(key);
            else Checks[key] = true;
        }

        public bool IsTaskDone()
        {
            return IsChecked(DateTime.MinValue);
        }

        public void ToggleTask()
        {
            Toggle(DateTime.MinValue);
        }

        public int CurrentStreak()
        {
            DateTime cursor = IsChecked(DateTime.Today) ? DateTime.Today : DateTime.Today.AddDays(-1);
            int streak = 0;
            while (IsChecked(cursor))
            {
                streak++;
                cursor = cursor.AddDays(-1);
            }
            return streak;
        }

        public string GetWeekdayNote(DayOfWeek dow)
        {
            string v;
            return WeekdayNotes != null && WeekdayNotes.TryGetValue(dow.ToString(), out v) ? v : "";
        }

        public void SetWeekdayNote(DayOfWeek dow, string note)
        {
            if (WeekdayNotes == null) WeekdayNotes = new Dictionary<string, string>();
            string key = dow.ToString();
            if (string.IsNullOrWhiteSpace(note)) WeekdayNotes.Remove(key);
            else WeekdayNotes[key] = note.Trim();
        }

        public string GetDateNote(DateTime d)
        {
            string v;
            return DateNotes != null && DateNotes.TryGetValue(d.ToString("yyyy-MM-dd"), out v) ? v : "";
        }

        public void SetDateNote(DateTime d, string note)
        {
            if (DateNotes == null) DateNotes = new Dictionary<string, string>();
            string key = d.ToString("yyyy-MM-dd");
            if (string.IsNullOrWhiteSpace(note)) DateNotes.Remove(key);
            else DateNotes[key] = note.Trim();
        }

        public bool HasAnyNoteForToday()
        {
            return !string.IsNullOrWhiteSpace(PermanentNote)
                || !string.IsNullOrWhiteSpace(GetWeekdayNote(DateTime.Today.DayOfWeek))
                || !string.IsNullOrWhiteSpace(GetDateNote(DateTime.Today));
        }
    }

    public class ProfileState
    {
        public int TotalXp { get; set; }
        public int FreezeCount { get; set; }
        public string FrozenDate { get; set; }

        public ProfileState()
        {
            TotalXp = 0;
            FreezeCount = 2;
            FrozenDate = "";
        }

        public int Level() { return (TotalXp / 100) + 1; }
        public float LevelProgress() { return (TotalXp % 100) / 100f; }
        public bool IsFrozenToday() { return FrozenDate == DateTime.Today.ToString("yyyy-MM-dd"); }
    }

    public static class TrackerStore
    {
        private static readonly string DataDir = Path.Combine(
            Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData),
            "SimpleHabitTracker"
        );
        private static readonly string DataFile = Path.Combine(DataDir, "tracker_v2.json");
        private static readonly string ProfileFile = Path.Combine(DataDir, "profile.json");
        private static readonly JavaScriptSerializer Json = new JavaScriptSerializer();
        private static readonly Random Rng = new Random();

        public static ProfileState LoadProfile()
        {
            try
            {
                if (File.Exists(ProfileFile))
                {
                    var p = Json.Deserialize<ProfileState>(File.ReadAllText(ProfileFile));
                    if (p != null) return p;
                }
            }
            catch { }
            return new ProfileState();
        }

        public static void SaveProfile(ProfileState p)
        {
            try
            {
                if (!Directory.Exists(DataDir)) Directory.CreateDirectory(DataDir);
                File.WriteAllText(ProfileFile, Json.Serialize(p));
            }
            catch { }
        }

        public static string AwardCheckIn(ProfileState p)
        {
            int roll = Rng.Next(100);
            int bonus = roll < 15 ? 15 : (roll < 35 ? 5 : 0);
            p.TotalXp += 10 + bonus;
            SaveProfile(p);
            if (bonus >= 15) return "Bonus Kejutan +15 XP! Konsistensimu luar biasa.";
            if (bonus > 0) return string.Format("Bonus +{0} XP! Teruskan langkah kecilmu.", bonus);
            return "+10 XP! Satu langkah lebih dekat ke targetmu.";
        }

        public static List<HabitEntry> Load()
        {
            try
            {
                if (File.Exists(DataFile))
                {
                    var list = Json.Deserialize<List<HabitEntry>>(File.ReadAllText(DataFile));
                    if (list != null && list.Count > 0)
                    {
                        foreach (var item in list)
                        {
                            if (item.Checks == null) item.Checks = new Dictionary<string, bool>();
                            if (item.WeekdayNotes == null) item.WeekdayNotes = new Dictionary<string, string>();
                            if (item.DateNotes == null) item.DateNotes = new Dictionary<string, string>();
                            if (item.PermanentNote == null) item.PermanentNote = "";
                        }
                        return list;
                    }
                }
            }
            catch { }

            var seeded = SeedDefaults();
            Save(seeded);
            return seeded;
        }

        public static void Save(List<HabitEntry> items)
        {
            try
            {
                if (!Directory.Exists(DataDir)) Directory.CreateDirectory(DataDir);
                File.WriteAllText(DataFile, Json.Serialize(items));
            }
            catch { }
        }

        private static List<HabitEntry> SeedDefaults()
        {
            var list = new List<HabitEntry>();
            string[] dailyNames = {
                "Minum 2.5 liter air",
                "Olahraga",
                "Tidur 8 jam",
                "Meditasi 15 menit",
                "Baca 20 halaman",
                "Kerja fokus 2 jam",
                "Jalan kaki 10 menit"
            };
            var rng = new Random(7);
            DateTime start = new DateTime(DateTime.Today.Year, DateTime.Today.Month, 1);
            int daysInMonth = DateTime.DaysInMonth(start.Year, start.Month);

            int id = 1;
            foreach (var name in dailyNames)
            {
                var h = new HabitEntry { Id = id++, Title = name, IsWeeklyTask = false };
                if (name == "Olahraga")
                {
                    h.PermanentNote = "Pemanasan 5 menit sebelum mulai & minum air cukup.";
                    h.SetWeekdayNote(DayOfWeek.Monday, "Upper body: Bench press, Pull up, Shoulder press");
                    h.SetWeekdayNote(DayOfWeek.Tuesday, "Lower body: Squat, Lunges, Calf raise");
                    h.SetWeekdayNote(DayOfWeek.Wednesday, "Cardio ringan & stretching");
                    h.SetWeekdayNote(DayOfWeek.Thursday, "Upper body: Dumbbell row, Push up, Bicep curl");
                    h.SetWeekdayNote(DayOfWeek.Friday, "Full body / Core");
                }
                for (int d = 0; d < Math.Min(DateTime.Today.Day, daysInMonth); d++)
                {
                    if (rng.NextDouble() < 0.72) h.Checks[start.AddDays(d).ToString("yyyy-MM-dd")] = true;
                }
                list.Add(h);
            }

            string[] taskNames = {
                "Rencanakan menu makan",
                "Jadwalkan olahraga",
                "Rapikan meja kerja",
                "Jurnal syukur",
                "Bersihkan kamar"
            };
            for (int i = 0; i < taskNames.Length; i++)
            {
                var t = new HabitEntry { Id = id++, Title = taskNames[i], IsWeeklyTask = true };
                if (i < 2) t.ToggleTask();
                list.Add(t);
            }
            return list;
        }
    }

    public static class DrawUtil
    {
        public static GraphicsPath RoundedRect(RectangleF b, float r)
        {
            float d = r * 2f;
            var p = new GraphicsPath();
            p.AddArc(b.X, b.Y, d, d, 180, 90);
            p.AddArc(b.Right - d, b.Y, d, d, 270, 90);
            p.AddArc(b.Right - d, b.Bottom - d, d, d, 0, 90);
            p.AddArc(b.X, b.Bottom - d, d, d, 90, 90);
            p.CloseFigure();
            return p;
        }

        public static void FillRound(Graphics g, Brush b, RectangleF r, float rad)
        {
            using (var path = RoundedRect(r, rad)) g.FillPath(b, path);
        }

        public static void DrawRound(Graphics g, Pen p, RectangleF r, float rad)
        {
            using (var path = RoundedRect(r, rad)) g.DrawPath(p, path);
        }
    }

    public class MainForm : Form
    {
        private List<HabitEntry> _items;
        private ProfileState _profile;
        private string _rewardMsg = "";
        private DateTime _currentMonth = new DateTime(DateTime.Today.Year, DateTime.Today.Month, 1);
        private int _scrollY = 0;
        private int _maxScroll = 0;

        // Dedicated spacious Detail & Catatan Panel (replaces cramped modal dialog)
        private Panel _detailPanel;
        private HabitEntry _detailHabit;

        // Smooth 60fps animation & hover tooltip state
        private Timer _animTimer;
        private float _popScale = 1f;
        private string _lastPopCell = "";
        private string _toastText = "";
        private int _toastAlpha = 0;
        private int _hoveredDayIdx = -1;
        private int _hoveredWeekIdx = -1;
        private readonly List<RectangleF> _dayHoverRects = new List<RectangleF>();
        private readonly List<RectangleF> _weekHoverRects = new List<RectangleF>();

        private readonly List<HitArea> _hits = new List<HitArea>();

        private class HitArea
        {
            public RectangleF Rect;
            public Action OnClick;
        }

        // Calm, accessible pastel & slate palette (improved contrast)
        private readonly Color BgColor = Color.FromArgb(245, 247, 251);
        private readonly Color CardBg = Color.White;
        private readonly Color SubtleBg = Color.FromArgb(248, 250, 253);
        private readonly Color BorderColor = Color.FromArgb(221, 227, 239);
        private readonly Color TextDark = Color.FromArgb(31, 36, 51);
        private readonly Color TextMuted = Color.FromArgb(86, 94, 118);
        private readonly Color[] WeekColors = {
            Color.FromArgb(62, 142, 186),  // W1 Blue
            Color.FromArgb(61, 154, 107),  // W2 Green
            Color.FromArgb(201, 101, 121), // W3 Pink
            Color.FromArgb(201, 134, 34),  // W4 Amber
            Color.FromArgb(107, 98, 199)   // W5 Lavender
        };
        private readonly Color Lavender = Color.FromArgb(107, 98, 199);
        private readonly Color DestructiveRed = Color.FromArgb(198, 59, 59);
        private readonly Color DestructiveRedSoft = Color.FromArgb(253, 236, 236);

        public MainForm()
        {
            Text = "HabitBox - Healthy Attention Habit Tracker";
            ClientSize = new Size(1160, 820);
            MinimumSize = new Size(980, 660);
            BackColor = BgColor;
            DoubleBuffered = true;
            StartPosition = FormStartPosition.CenterScreen;

            _items = TrackerStore.Load();
            _profile = TrackerStore.LoadProfile();

            _animTimer = new Timer { Interval = 16 };
            _animTimer.Tick += delegate
            {
                bool dirty = false;
                if (_popScale > 1.005f)
                {
                    _popScale += (1f - _popScale) * 0.22f;
                    dirty = true;
                }
                else if (_popScale != 1f)
                {
                    _popScale = 1f;
                    dirty = true;
                }
                if (_toastAlpha > 0)
                {
                    _toastAlpha = Math.Max(0, _toastAlpha - 3);
                    dirty = true;
                }
                if (dirty && _detailPanel == null) Invalidate();
            };
            _animTimer.Start();

            MouseMove += delegate(object s, MouseEventArgs e)
            {
                if (_detailPanel != null) return;
                int newDay = -1;
                for (int i = 0; i < _dayHoverRects.Count; i++)
                {
                    if (_dayHoverRects[i].Contains(e.Location)) { newDay = i; break; }
                }
                int newWk = -1;
                for (int i = 0; i < _weekHoverRects.Count; i++)
                {
                    if (_weekHoverRects[i].Contains(e.Location)) { newWk = i; break; }
                }
                if (newDay != _hoveredDayIdx || newWk != _hoveredWeekIdx)
                {
                    _hoveredDayIdx = newDay;
                    _hoveredWeekIdx = newWk;
                    Invalidate();
                }
            };

            MouseWheel += delegate(object s, MouseEventArgs e)
            {
                if (_detailPanel != null) return;
                _scrollY = Math.Max(0, Math.Min(_maxScroll, _scrollY - e.Delta / 2));
                Invalidate();
            };

            MouseClick += delegate(object s, MouseEventArgs e)
            {
                if (_detailPanel != null) return;
                for (int i = _hits.Count - 1; i >= 0; i--)
                {
                    if (_hits[i].Rect.Contains(e.Location))
                    {
                        _hits[i].OnClick();
                        return;
                    }
                }
            };

            Resize += delegate
            {
                if (_detailPanel != null)
                {
                    _detailPanel.Size = ClientSize;
                }
                Invalidate();
            };
        }

        private string DayInitialId(DayOfWeek dow)
        {
            switch (dow)
            {
                case DayOfWeek.Monday: return "S";
                case DayOfWeek.Tuesday: return "S";
                case DayOfWeek.Wednesday: return "R";
                case DayOfWeek.Thursday: return "K";
                case DayOfWeek.Friday: return "J";
                case DayOfWeek.Saturday: return "S";
                default: return "M";
            }
        }

        private string DayShortId(DayOfWeek dow)
        {
            switch (dow)
            {
                case DayOfWeek.Monday: return "Sen";
                case DayOfWeek.Tuesday: return "Sel";
                case DayOfWeek.Wednesday: return "Rab";
                case DayOfWeek.Thursday: return "Kam";
                case DayOfWeek.Friday: return "Jum";
                case DayOfWeek.Saturday: return "Sab";
                default: return "Min";
            }
        }

        private string DayFullNameId(DayOfWeek dow)
        {
            switch (dow)
            {
                case DayOfWeek.Monday: return "Senin";
                case DayOfWeek.Tuesday: return "Selasa";
                case DayOfWeek.Wednesday: return "Rabu";
                case DayOfWeek.Thursday: return "Kamis";
                case DayOfWeek.Friday: return "Jumat";
                case DayOfWeek.Saturday: return "Sabtu";
                default: return "Minggu";
            }
        }

        protected override void OnPaint(PaintEventArgs e)
        {
            base.OnPaint(e);
            if (_detailPanel != null) return;

            var g = e.Graphics;
            g.SmoothingMode = SmoothingMode.AntiAlias;
            g.TextRenderingHint = TextRenderingHint.ClearTypeGridFit;
            _hits.Clear();

            int w = ClientSize.Width;
            int h = ClientSize.Height;
            int pad = 24;
            int y = 20 - _scrollY;

            var daily = _items.Where(x => !x.IsWeeklyTask).ToList();
            var tasks = _items.Where(x => x.IsWeeklyTask).ToList();

            // 1. Healthy Attention & Natural Stopping Point Banner
            var motRect = new RectangleF(pad, y, w - pad * 2, 74);
            PaintMotivationBar(g, daily, motRect);
            y += 90;

            // 2. Header Card (HABITBOX + Month + Daily Progress Chart + Overall Donut)
            var hdrRect = new RectangleF(pad, y, w - pad * 2, 118);
            PaintHeaderCard(g, daily, hdrRect);
            y += 136;

            // 3. Daily Habits Table (Spacious rows: 42px each)
            int tableH = 104 + Math.Max(1, daily.Count) * 42 + 16;
            var tableRect = new RectangleF(pad, y, w - pad * 2, tableH);
            PaintDailyTable(g, daily, tableRect);
            y += tableH + 18;

            // 4. Weekly Progress Rings
            var wpRect = new RectangleF(pad, y, w - pad * 2, 128);
            PaintWeeklyProgress(g, daily, wpRect);
            y += 146;

            // 5. Weekly Tasks Section
            int taskH = 66 + Math.Max(1, tasks.Count) * 40 + 16;
            var taskRect = new RectangleF(pad, y, w - pad * 2, taskH);
            PaintWeeklyTasks(g, tasks, taskRect);
            y += taskH + 28;

            _maxScroll = Math.Max(0, (y + _scrollY) - h);
            if (_scrollY > _maxScroll) _scrollY = _maxScroll;

            // Floating XP Toast
            if (_toastAlpha > 0 && !string.IsNullOrEmpty(_toastText))
            {
                var tRect = new RectangleF(w - 360, h - 66, 336, 44);
                using (var tb = new SolidBrush(Color.FromArgb(Math.Min(245, _toastAlpha), 233, 246, 239)))
                using (var tp = new Pen(Color.FromArgb(_toastAlpha, 61, 154, 107), 1.2f))
                using (var tf = new Font("Segoe UI", 9f, FontStyle.Bold))
                using (var tt = new SolidBrush(Color.FromArgb(_toastAlpha, 31, 90, 58)))
                {
                    DrawUtil.FillRound(g, tb, tRect, 12f);
                    DrawUtil.DrawRound(g, tp, tRect, 12f);
                    var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                    g.DrawString("🌱 " + _toastText, tf, tt, tRect, sfC);
                }
            }
        }

        private void DrawCardSurface(Graphics g, RectangleF rect, Color bgCol, Color borderCol, float radius)
        {
            var shadowRect = new RectangleF(rect.X, rect.Y + 3f, rect.Width, rect.Height);
            using (var sh = new SolidBrush(Color.FromArgb(14, 26, 32, 51)))
            using (var bg = new SolidBrush(bgCol))
            using (var pen = new Pen(borderCol, 1f))
            {
                DrawUtil.FillRound(g, sh, shadowRect, radius);
                DrawUtil.FillRound(g, bg, rect, radius);
                DrawUtil.DrawRound(g, pen, rect, radius);
            }
        }

        private void TriggerRewardToast(string msg)
        {
            _rewardMsg = msg;
            _toastText = msg;
            _toastAlpha = 255;
        }

        private void PaintMotivationBar(Graphics g, List<HabitEntry> daily, RectangleF rect)
        {
            int remaining = daily.Count(h => !h.IsChecked(DateTime.Today));
            bool allDone = daily.Count > 0 && remaining == 0;
            bool frozen = _profile.IsFrozenToday();

            Color bgCol = allDone ? Color.FromArgb(233, 246, 239) : CardBg;
            Color brdCol = allDone ? Color.FromArgb(145, 209, 175) : BorderColor;
            DrawCardSurface(g, rect, bgCol, brdCol, 16f);

            string status = allDone
                ? "✓ Target hari ini selesai! Istirahatlah dengan tenang."
                : (frozen
                    ? "Mode Istirahat aktif hari ini. Streak Anda aman."
                    : string.Format("Tinggal {0} kebiasaan lagi hari ini.", remaining));

            using (var sf = new Font("Segoe UI", 10.5f, FontStyle.Bold))
            using (var lf = new Font("Segoe UI", 9f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            using (var gb = new SolidBrush(WeekColors[1]))
            {
                g.DrawString(status, sf, allDone ? gb : tb, rect.X + 18, rect.Y + 12);
                string sub = string.Format("Level {0}  •  {1} XP", _profile.Level(), _profile.TotalXp);
                if (!string.IsNullOrEmpty(_rewardMsg)) sub = sub + "   |   " + _rewardMsg;
                g.DrawString(sub, lf, string.IsNullOrEmpty(_rewardMsg) ? mb : gb, rect.X + 18, rect.Y + 35);
            }

            var barTrack = new RectangleF(rect.X + 18, rect.Bottom - 14, rect.Width - 180, 6);
            using (var tb = new SolidBrush(Color.FromArgb(230, 234, 244)))
            using (var fb = new SolidBrush(Lavender))
            {
                DrawUtil.FillRound(g, tb, barTrack, 3f);
                float prog = _profile.LevelProgress();
                if (prog > 0f) DrawUtil.FillRound(g, fb, new RectangleF(barTrack.X, barTrack.Y, Math.Max(6f, barTrack.Width * prog), 6), 3f);
            }

            var frRect = new RectangleF(rect.Right - 142, rect.Y + 16, 124, 34);
            using (var fb = new SolidBrush(frozen ? WeekColors[0] : Color.FromArgb(234, 244, 250)))
            using (var ff = new Font("Segoe UI", 9f, FontStyle.Bold))
            using (var ftb = new SolidBrush(frozen ? Color.White : WeekColors[0]))
            {
                DrawUtil.FillRound(g, fb, frRect, 10f);
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                string txt = frozen ? "❄ Freeze Aktif" : string.Format("❄ Freeze ({0})", _profile.FreezeCount);
                g.DrawString(txt, ff, ftb, frRect, sfC);
            }
            _hits.Add(new HitArea
            {
                Rect = frRect,
                OnClick = delegate
                {
                    if (!_profile.IsFrozenToday() && _profile.FreezeCount > 0)
                    {
                        _profile.FreezeCount--;
                        _profile.FrozenDate = DateTime.Today.ToString("yyyy-MM-dd");
                        _rewardMsg = "Streak Freeze aktif hari ini. Istirahat tanpa rasa bersalah.";
                        TrackerStore.SaveProfile(_profile);
                        Invalidate();
                    }
                }
            });
        }

        private void PaintHeaderCard(Graphics g, List<HabitEntry> daily, RectangleF rect)
        {
            using (var bg = new SolidBrush(CardBg))
            using (var pen = new Pen(BorderColor, 1f))
            {
                DrawUtil.FillRound(g, bg, rect, 16f);
                DrawUtil.DrawRound(g, pen, rect, 16f);
            }

            int daysInMonth = DateTime.DaysInMonth(_currentMonth.Year, _currentMonth.Month);
            using (var tf = new Font("Segoe UI", 16f, FontStyle.Bold))
            using (var mf = new Font("Segoe UI", 9.5f, FontStyle.Bold))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            {
                g.DrawString("HABITBOX", tf, tb, rect.X + 20, rect.Y + 18);
                var prevR = new RectangleF(rect.X + 18, rect.Y + 58, 28, 28);
                var nextR = new RectangleF(rect.X + 202, rect.Y + 58, 28, 28);
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                g.DrawString("<", mf, tb, prevR, sfC);
                g.DrawString(string.Format("{0} ({1} hari)", _currentMonth.ToString("MMMM yyyy"), daysInMonth), mf, mb, new RectangleF(rect.X + 46, rect.Y + 58, 156, 28), sfC);
                g.DrawString(">", mf, tb, nextR, sfC);

                _hits.Add(new HitArea { Rect = prevR, OnClick = delegate { _currentMonth = _currentMonth.AddMonths(-1); Invalidate(); } });
                _hits.Add(new HitArea { Rect = nextR, OnClick = delegate { _currentMonth = _currentMonth.AddMonths(1); Invalidate(); } });
            }

            float chartX = rect.X + 260;
            float chartW = rect.Width - 400;
            float chartY = rect.Y + 32;
            float chartH = 66;

            using (var lf = new Font("Segoe UI", 8.5f, FontStyle.Bold))
            using (var mb = new SolidBrush(TextMuted))
            {
                g.DrawString("DAILY PROGRESS", lf, mb, chartX, rect.Y + 14);
            }

            int totalDone = 0;
            if (chartW > 60)
            {
                var pts = new PointF[daysInMonth];
                for (int d = 0; d < daysInMonth; d++)
                {
                    DateTime date = _currentMonth.AddDays(d);
                    int done = daily.Count(h => h.IsChecked(date));
                    totalDone += done;
                    float ratio = daily.Count == 0 ? 0f : (float)done / daily.Count;
                    float px = chartX + (daysInMonth > 1 ? d * (chartW / (daysInMonth - 1)) : 0);
                    float py = chartY + chartH - (ratio * (chartH - 6)) - 3;
                    pts[d] = new PointF(px, py);
                }
                if (pts.Length >= 2)
                {
                    using (var fillPath = new GraphicsPath())
                    {
                        fillPath.AddLines(pts);
                        fillPath.AddLine(pts[pts.Length - 1].X, chartY + chartH, pts[0].X, chartY + chartH);
                        fillPath.CloseFigure();
                        using (var fb = new SolidBrush(Color.FromArgb(55, Lavender.R, Lavender.G, Lavender.B)))
                            g.FillPath(fb, fillPath);
                    }
                    using (var lp = new Pen(Lavender, 2.2f))
                        g.DrawLines(lp, pts);
                }
            }

            int totalPossible = Math.Max(1, daily.Count * daysInMonth);
            int pct = daily.Count == 0 ? 0 : (int)Math.Round((double)totalDone * 100 / totalPossible);
            PaintDonut(g, new RectangleF(rect.Right - 102, rect.Y + 21, 76, 76), pct, Lavender);
        }

        private void PaintDailyTable(Graphics g, List<HabitEntry> daily, RectangleF rect)
        {
            using (var bg = new SolidBrush(CardBg))
            using (var pen = new Pen(BorderColor, 1f))
            {
                DrawUtil.FillRound(g, bg, rect, 16f);
                DrawUtil.DrawRound(g, pen, rect, 16f);
            }

            int daysInMonth = DateTime.DaysInMonth(_currentMonth.Year, _currentMonth.Month);
            int totalWeeks = daysInMonth > 28 ? 5 : 4;

            float leftColW = 245f;
            float rightProgW = 115f;
            float gridW = rect.Width - 36 - leftColW - rightProgW;
            float cellStep = gridW / daysInMonth;
            float boxSize = Math.Min(17f, cellStep - 3f);

            using (var hf = new Font("Segoe UI", 11f, FontStyle.Bold))
            using (var hintF = new Font("Segoe UI", 8.5f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            {
                g.DrawString("DAILY HABITS", hf, tb, rect.X + 20, rect.Y + 14);
                g.DrawString("Klik nama kebiasaan untuk membuka Detail & Catatan 3 Lapis", hintF, mb, rect.X + 145, rect.Y + 17);
            }

            var addRect = new RectangleF(rect.Right - 148, rect.Y + 12, 128, 30);
            using (var ab = new SolidBrush(WeekColors[0]))
            using (var af = new Font("Segoe UI", 9f, FontStyle.Bold))
            using (var wb = new SolidBrush(Color.White))
            {
                DrawUtil.FillRound(g, ab, addRect, 9f);
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                g.DrawString("+ Kebiasaan", af, wb, addRect, sfC);
            }
            _hits.Add(new HitArea { Rect = addRect, OnClick = delegate { OpenSimpleEditor(null, false); } });

            // Week Banners + Day letters + Numbers
            float gx = rect.X + 18 + leftColW;
            float wy = rect.Y + 52;
            using (var wf = new Font("Segoe UI", 8f, FontStyle.Bold))
            using (var df = new Font("Segoe UI", 7.5f, FontStyle.Bold))
            using (var nf = new Font("Segoe UI", 7.5f))
            using (var wb = new SolidBrush(Color.White))
            using (var mb = new SolidBrush(TextMuted))
            using (var tb = new SolidBrush(TextDark))
            using (var todayB = new SolidBrush(WeekColors[0]))
            {
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                for (int wk = 0; wk < totalWeeks; wk++)
                {
                    int startDay = wk * 7;
                    int countInWeek = Math.Min(7, daysInMonth - startDay);
                    if (countInWeek <= 0) continue;

                    var wRect = new RectangleF(gx + startDay * cellStep + 1, wy, countInWeek * cellStep - 2, 19);
                    using (var wbr = new SolidBrush(WeekColors[wk]))
                        DrawUtil.FillRound(g, wbr, wRect, 5f);
                    string wLabel = countInWeek >= 4 ? ("WEEK " + (wk + 1)) : ("W" + (wk + 1));
                    g.DrawString(wLabel, wf, wb, wRect, sfC);

                    for (int d = 0; d < countInWeek; d++)
                    {
                        DateTime date = _currentMonth.AddDays(startDay + d);
                        bool isToday = date == DateTime.Today;
                        float cx = gx + (startDay + d) * cellStep;
                        g.DrawString(DayInitialId(date.DayOfWeek), df, isToday ? todayB : mb, new RectangleF(cx, wy + 20, cellStep, 13), sfC);
                        g.DrawString(date.Day.ToString(), nf, isToday ? todayB : tb, new RectangleF(cx, wy + 33, cellStep, 13), sfC);
                    }
                }
            }

            // Habit Rows (spacious 42px per row + divider)
            float ry = rect.Y + 104;
            using (var rf = new Font("Segoe UI", 10f, FontStyle.Bold))
            using (var subf = new Font("Segoe UI", 8f))
            using (var smf = new Font("Segoe UI", 8.5f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            using (var blueB = new SolidBrush(WeekColors[0]))
            using (var delB = new SolidBrush(DestructiveRed))
            using (var divPen = new Pen(Color.FromArgb(240, 243, 249), 1f))
            {
                for (int idx = 0; idx < daily.Count; idx++)
                {
                    var item = daily[idx];
                    var nameRect = new RectangleF(rect.X + 20, ry + 4, leftColW - 62, 34);
                    string todayNote = item.GetWeekdayNote(DateTime.Today.DayOfWeek);
                    string titleStr = item.HasAnyNoteForToday() ? (item.Title + "  📝") : item.Title;
                    g.DrawString(titleStr, rf, tb, new RectangleF(nameRect.X, nameRect.Y, nameRect.Width, 18));

                    string metaLine = !string.IsNullOrWhiteSpace(todayNote)
                        ? todayNote
                        : string.Format("🔥 {0} hari streak", item.CurrentStreak());
                    g.DrawString(metaLine, subf, !string.IsNullOrWhiteSpace(todayNote) ? blueB : mb, new RectangleF(nameRect.X, nameRect.Y + 18, nameRect.Width, 14));

                    HabitEntry capItem = item;
                    _hits.Add(new HitArea { Rect = nameRect, OnClick = delegate { OpenDetailPanel(capItem); } });

                    var editR = new RectangleF(rect.X + leftColW - 38, ry + 10, 20, 20);
                    var delR = new RectangleF(rect.X + leftColW - 14, ry + 10, 20, 20);
                    var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                    g.DrawString("✎", smf, mb, editR, sfC);
                    g.DrawString("✕", smf, delB, delR, sfC);

                    _hits.Add(new HitArea { Rect = editR, OnClick = delegate { OpenSimpleEditor(capItem, false); } });
                    _hits.Add(new HitArea { Rect = delR, OnClick = delegate { ConfirmDelete(capItem); } });

                    int rowDone = 0;
                    for (int d = 0; d < daysInMonth; d++)
                    {
                        int wk = d / 7;
                        DateTime date = _currentMonth.AddDays(d);
                        bool done = item.IsChecked(date);
                        if (done) rowDone++;

                        var cRect = new RectangleF(
                            gx + d * cellStep + (cellStep - boxSize) / 2f,
                            ry + 11,
                            boxSize,
                            boxSize
                        );
                        string cellKey = item.Id + ":" + date.ToString("yyyy-MM-dd");
                        float sc = (cellKey == _lastPopCell) ? _popScale : 1f;
                        float drawSize = boxSize * sc;
                        float offset = (drawSize - boxSize) / 2f;
                        var drawRect = new RectangleF(cRect.X - offset, cRect.Y - offset, drawSize, drawSize);
                        using (var cb = new SolidBrush(done ? WeekColors[wk] : SubtleBg))
                        using (var cp = new Pen(done ? WeekColors[wk] : BorderColor, 1f))
                        {
                            DrawUtil.FillRound(g, cb, drawRect, 4f);
                            DrawUtil.DrawRound(g, cp, drawRect, 4f);
                        }
                        if (done)
                        {
                            using (var wb = new SolidBrush(Color.White))
                                g.DrawString("✓", smf, wb, drawRect, sfC);
                        }

                        DateTime capDate = date;
                        _hits.Add(new HitArea
                        {
                            Rect = cRect,
                            OnClick = delegate
                            {
                                bool wasDone = capItem.IsChecked(capDate);
                                capItem.Toggle(capDate);
                                TrackerStore.Save(_items);
                                if (!wasDone)
                                {
                                    _lastPopCell = capItem.Id + ":" + capDate.ToString("yyyy-MM-dd");
                                    _popScale = 1.24f;
                                    TriggerRewardToast(TrackerStore.AwardCheckIn(_profile));
                                }
                                Invalidate();
                            }
                        });
                    }

                    float px = rect.Right - rightProgW - 10;
                    float ratio = (float)rowDone / daysInMonth;
                    var pTrack = new RectangleF(px, ry + 15, 58, 10);
                    using (var ptb = new SolidBrush(Color.FromArgb(234, 238, 247)))
                    using (var pfb = new SolidBrush(Lavender))
                    {
                        DrawUtil.FillRound(g, ptb, pTrack, 5f);
                        if (ratio > 0f) DrawUtil.FillRound(g, pfb, new RectangleF(px, ry + 15, Math.Max(6f, 58f * ratio), 10), 5f);
                    }
                    g.DrawString(string.Format("{0}/{1}", rowDone, daysInMonth), smf, mb, px + 63, ry + 12);

                    if (idx < daily.Count - 1)
                    {
                        g.DrawLine(divPen, rect.X + 20, ry + 41, rect.Right - 20, ry + 41);
                    }
                    ry += 42;
                }
            }
        }

        private void PaintWeeklyProgress(Graphics g, List<HabitEntry> daily, RectangleF rect)
        {
            using (var bg = new SolidBrush(CardBg))
            using (var pen = new Pen(BorderColor, 1f))
            {
                DrawUtil.FillRound(g, bg, rect, 16f);
                DrawUtil.DrawRound(g, pen, rect, 16f);
            }

            using (var hf = new Font("Segoe UI", 10.5f, FontStyle.Bold))
            using (var tb = new SolidBrush(TextDark))
            {
                g.DrawString("WEEKLY PROGRESS", hf, tb, rect.X + 20, rect.Y + 14);
            }

            int daysInMonth = DateTime.DaysInMonth(_currentMonth.Year, _currentMonth.Month);
            int totalWeeks = daysInMonth > 28 ? 5 : 4;
            float areaW = rect.Width - 220;
            float step = areaW / totalWeeks;

            for (int wk = 0; wk < totalWeeks; wk++)
            {
                int done = 0;
                int possible = 0;
                for (int d = 0; d < 7; d++)
                {
                    int dayNum = wk * 7 + d + 1;
                    if (dayNum <= daysInMonth)
                    {
                        DateTime date = _currentMonth.AddDays(dayNum - 1);
                        done += daily.Count(h => h.IsChecked(date));
                        possible += daily.Count;
                    }
                }
                int pct = possible == 0 ? 0 : (int)Math.Round((double)done * 100 / possible);
                float cx = rect.X + 195 + wk * step + (step - 66) / 2f;
                PaintDonut(g, new RectangleF(cx, rect.Y + 20, 66, 66), pct, WeekColors[wk]);

                using (var lf = new Font("Segoe UI", 9f, FontStyle.Bold))
                using (var mb = new SolidBrush(TextMuted))
                {
                    var sfC = new StringFormat { Alignment = StringAlignment.Center };
                    g.DrawString("Week " + (wk + 1), lf, mb, new RectangleF(cx - 10, rect.Y + 92, 86, 20), sfC);
                }
            }
        }

        private void PaintWeeklyTasks(Graphics g, List<HabitEntry> tasks, RectangleF rect)
        {
            using (var bg = new SolidBrush(CardBg))
            using (var pen = new Pen(BorderColor, 1f))
            {
                DrawUtil.FillRound(g, bg, rect, 16f);
                DrawUtil.DrawRound(g, pen, rect, 16f);
            }

            int doneCount = tasks.Count(t => t.IsTaskDone());
            using (var hf = new Font("Segoe UI", 11f, FontStyle.Bold))
            using (var sf = new Font("Segoe UI", 9f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            {
                g.DrawString("TUGAS MINGGUAN", hf, tb, rect.X + 20, rect.Y + 14);
                g.DrawString(string.Format("Selesai {0} dari {1} tugas", doneCount, tasks.Count), sf, mb, rect.X + 185, rect.Y + 17);
            }

            var addRect = new RectangleF(rect.Right - 140, rect.Y + 12, 120, 30);
            using (var ab = new SolidBrush(WeekColors[1]))
            using (var af = new Font("Segoe UI", 9f, FontStyle.Bold))
            using (var wb = new SolidBrush(Color.White))
            {
                DrawUtil.FillRound(g, ab, addRect, 9f);
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                g.DrawString("+ Tugas", af, wb, addRect, sfC);
            }
            _hits.Add(new HitArea { Rect = addRect, OnClick = delegate { OpenSimpleEditor(null, true); } });

            float ty = rect.Y + 54;
            using (var rf = new Font("Segoe UI", 10f))
            using (var rfStrike = new Font("Segoe UI", 10f, FontStyle.Strikeout))
            using (var smf = new Font("Segoe UI", 9f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            using (var delB = new SolidBrush(DestructiveRed))
            {
                foreach (var t in tasks)
                {
                    bool done = t.IsTaskDone();
                    var rowR = new RectangleF(rect.X + 18, ty, rect.Width - 36, 34);
                    using (var rbg = new SolidBrush(SubtleBg))
                    using (var rpen = new Pen(Color.FromArgb(234, 239, 247), 1f))
                    {
                        DrawUtil.FillRound(g, rbg, rowR, 9f);
                        DrawUtil.DrawRound(g, rpen, rowR, 9f);
                    }

                    var chkR = new RectangleF(rowR.X + 10, rowR.Y + 7, 20, 20);
                    using (var cb = new SolidBrush(done ? WeekColors[1] : Color.White))
                    using (var cp = new Pen(done ? WeekColors[1] : BorderColor, 1f))
                    {
                        DrawUtil.FillRound(g, cb, chkR, 5f);
                        DrawUtil.DrawRound(g, cp, chkR, 5f);
                    }
                    var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                    if (done)
                    {
                        using (var wb = new SolidBrush(Color.White))
                            g.DrawString("✓", smf, wb, chkR, sfC);
                    }

                    var titleR = new RectangleF(rowR.X + 40, rowR.Y + 7, rowR.Width - 105, 22);
                    string tTitle = t.HasAnyNoteForToday() ? (t.Title + "  📝") : t.Title;
                    g.DrawString(tTitle, done ? rfStrike : rf, done ? mb : tb, titleR);

                    HabitEntry capT = t;
                    _hits.Add(new HitArea { Rect = titleR, OnClick = delegate { OpenDetailPanel(capT); } });

                    var editR = new RectangleF(rowR.Right - 52, rowR.Y + 7, 20, 20);
                    var delR = new RectangleF(rowR.Right - 26, rowR.Y + 7, 20, 20);
                    g.DrawString("✎", smf, mb, editR, sfC);
                    g.DrawString("✕", smf, delB, delR, sfC);

                    _hits.Add(new HitArea { Rect = chkR, OnClick = delegate { capT.ToggleTask(); TrackerStore.Save(_items); Invalidate(); } });
                    _hits.Add(new HitArea { Rect = editR, OnClick = delegate { OpenSimpleEditor(capT, true); } });
                    _hits.Add(new HitArea { Rect = delR, OnClick = delegate { ConfirmDelete(capT); } });

                    ty += 40;
                }
            }
        }

        private void PaintDonut(Graphics g, RectangleF rect, int pct, Color ringColor)
        {
            using (var trackPen = new Pen(Color.FromArgb(233, 236, 245), 7f))
            using (var fillPen = new Pen(ringColor, 7f) { StartCap = LineCap.Round, EndCap = LineCap.Round })
            using (var pf = new Font("Segoe UI", 11.5f, FontStyle.Bold))
            using (var tb = new SolidBrush(TextDark))
            {
                g.DrawEllipse(trackPen, rect);
                if (pct > 0) g.DrawArc(fillPen, rect, -90f, 360f * (pct / 100f));
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                g.DrawString(pct + "%", pf, tb, rect, sfC);
            }
        }

        /// <summary>
        /// Dedicated spacious full-window Detail & Catatan 3-Lapis view (replaces cramped modal dialog).
        /// </summary>
        private void OpenDetailPanel(HabitEntry item)
        {
            CloseDetailPanel();
            _detailHabit = item;

            int daysInMonth = DateTime.DaysInMonth(_currentMonth.Year, _currentMonth.Month);
            int monthDone = 0;
            for (int d = 1; d <= daysInMonth; d++)
            {
                if (item.IsChecked(_currentMonth.AddDays(d - 1))) monthDone++;
            }
            int monthPct = (int)Math.Round((double)monthDone * 100 / Math.Max(1, daysInMonth));

            _detailPanel = new Panel
            {
                Location = new Point(0, 0),
                Size = ClientSize,
                BackColor = BgColor,
                AutoScroll = true
            };

            int contentW = Math.Min(860, ClientSize.Width - 64);
            int leftX = Math.Max(24, (ClientSize.Width - contentW) / 2);

            // Header Card
            var hdrPanel = new Panel
            {
                Location = new Point(leftX, 20),
                Size = new Size(contentW, 92),
                BackColor = CardBg
            };
            var btnBack = new Button
            {
                Text = "← Kembali",
                Location = new Point(16, 16),
                Size = new Size(100, 32),
                FlatStyle = FlatStyle.Flat,
                BackColor = SubtleBg,
                ForeColor = TextDark,
                Font = new Font("Segoe UI", 9.5f, FontStyle.Bold)
            };
            btnBack.FlatAppearance.BorderColor = BorderColor;
            btnBack.Click += delegate { CloseDetailPanel(); Invalidate(); };

            var lblTitle = new Label
            {
                Text = item.Title,
                Location = new Point(128, 16),
                AutoSize = true,
                Font = new Font("Segoe UI", 16f, FontStyle.Bold),
                ForeColor = TextDark
            };
            var lblMeta = new Label
            {
                Text = string.Format("🔥 {0} hari streak   •   📊 {1}% bulan ini ({2}/{3})", item.CurrentStreak(), monthPct, monthDone, daysInMonth),
                Location = new Point(128, 52),
                AutoSize = true,
                Font = new Font("Segoe UI", 9.5f, FontStyle.Bold),
                ForeColor = Lavender
            };
            var btnEditName = new Button
            {
                Text = "Edit Nama",
                Location = new Point(contentW - 230, 26),
                Size = new Size(96, 34),
                FlatStyle = FlatStyle.Flat,
                BackColor = Lavender,
                ForeColor = Color.White,
                Font = new Font("Segoe UI", 9f, FontStyle.Bold)
            };
            btnEditName.FlatAppearance.BorderSize = 0;
            btnEditName.Click += delegate
            {
                OpenSimpleEditor(item, item.IsWeeklyTask);
                lblTitle.Text = item.Title;
            };

            var btnDelHabit = new Button
            {
                Text = "Hapus",
                Location = new Point(contentW - 122, 26),
                Size = new Size(104, 34),
                FlatStyle = FlatStyle.Flat,
                BackColor = DestructiveRedSoft,
                ForeColor = DestructiveRed,
                Font = new Font("Segoe UI", 9f, FontStyle.Bold)
            };
            btnDelHabit.FlatAppearance.BorderColor = DestructiveRed;
            btnDelHabit.Click += delegate
            {
                if (MessageBox.Show("Hapus \"" + item.Title + "\"?", "Konfirmasi Hapus", MessageBoxButtons.YesNo, MessageBoxIcon.Warning) == DialogResult.Yes)
                {
                    _items.Remove(item);
                    TrackerStore.Save(_items);
                    CloseDetailPanel();
                    Invalidate();
                }
            };

            hdrPanel.Controls.AddRange(new Control[] { btnBack, lblTitle, lblMeta, btnEditName, btnDelHabit });

            // Lapis 1: Catatan Permanen
            var permPanel = new Panel { Location = new Point(leftX, 128), Size = new Size(contentW, 146), BackColor = CardBg };
            var lblPerm = new Label { Text = "1. Catatan Permanen", Location = new Point(18, 14), AutoSize = true, Font = new Font("Segoe UI", 11f, FontStyle.Bold), ForeColor = TextDark };
            var lblPermSub = new Label { Text = "Selalu muncul setiap hari dan hanya terhapus jika Anda menghapusnya.", Location = new Point(18, 38), AutoSize = true, Font = new Font("Segoe UI", 8.5f), ForeColor = TextMuted };
            var tbPerm = new TextBox { Text = item.PermanentNote ?? "", Multiline = true, Location = new Point(18, 62), Size = new Size(contentW - 36, 66), Font = new Font("Segoe UI", 10f), BorderStyle = BorderStyle.FixedSingle };
            var btnClearPerm = new Button
            {
                Text = "Hapus Catatan Permanen",
                Location = new Point(contentW - 208, 14),
                Size = new Size(190, 28),
                FlatStyle = FlatStyle.Flat,
                BackColor = DestructiveRedSoft,
                ForeColor = DestructiveRed,
                Font = new Font("Segoe UI", 8.5f, FontStyle.Bold)
            };
            btnClearPerm.FlatAppearance.BorderColor = DestructiveRed;
            btnClearPerm.Click += delegate { tbPerm.Text = ""; };
            permPanel.Controls.AddRange(new Control[] { lblPerm, lblPermSub, tbPerm, btnClearPerm });

            // Lapis 2: Jadwal Harian Berulang (Senin - Minggu)
            var wkPanel = new Panel { Location = new Point(leftX, 290), Size = new Size(contentW, 200), BackColor = CardBg };
            var lblWk = new Label { Text = "2. Jadwal Harian Berulang (Senin - Minggu)", Location = new Point(18, 14), AutoSize = true, Font = new Font("Segoe UI", 11f, FontStyle.Bold), ForeColor = TextDark };
            var lblWkSub = new Label { Text = "Jadwal di hari tertentu akan otomatis berulang pada hari yang sama di minggu berikutnya.", Location = new Point(18, 38), AutoSize = true, Font = new Font("Segoe UI", 8.5f), ForeColor = TextMuted };

            DayOfWeek[] dows = { DayOfWeek.Monday, DayOfWeek.Tuesday, DayOfWeek.Wednesday, DayOfWeek.Thursday, DayOfWeek.Friday, DayOfWeek.Saturday, DayOfWeek.Sunday };
            DayOfWeek activeDow = DateTime.Today.DayOfWeek;
            var tbWk = new TextBox { Text = item.GetWeekdayNote(activeDow), Multiline = true, Location = new Point(18, 108), Size = new Size(contentW - 36, 72), Font = new Font("Segoe UI", 10f), BorderStyle = BorderStyle.FixedSingle };

            var dayButtons = new Button[7];
            for (int i = 0; i < 7; i++)
            {
                DayOfWeek d = dows[i];
                bool sel = d == activeDow;
                bool hasNote = !string.IsNullOrWhiteSpace(item.GetWeekdayNote(d));
                var btn = new Button
                {
                    Text = DayShortId(d) + (hasNote ? " •" : ""),
                    Location = new Point(18 + i * 76, 66),
                    Size = new Size(70, 32),
                    FlatStyle = FlatStyle.Flat,
                    BackColor = sel ? WeekColors[0] : (hasNote ? Color.FromArgb(234, 244, 250) : SubtleBg),
                    ForeColor = sel ? Color.White : TextDark,
                    Font = new Font("Segoe UI", 9f, FontStyle.Bold)
                };
                btn.FlatAppearance.BorderColor = sel ? WeekColors[0] : BorderColor;
                int capturedIdx = i;
                btn.Click += delegate
                {
                    item.SetWeekdayNote(activeDow, tbWk.Text);
                    activeDow = dows[capturedIdx];
                    tbWk.Text = item.GetWeekdayNote(activeDow);
                    for (int j = 0; j < 7; j++)
                    {
                        bool isSel = dows[j] == activeDow;
                        bool hasN = !string.IsNullOrWhiteSpace(item.GetWeekdayNote(dows[j]));
                        dayButtons[j].Text = DayShortId(dows[j]) + (hasN ? " •" : "");
                        dayButtons[j].BackColor = isSel ? WeekColors[0] : (hasN ? Color.FromArgb(234, 244, 250) : SubtleBg);
                        dayButtons[j].ForeColor = isSel ? Color.White : TextDark;
                    }
                };
                dayButtons[i] = btn;
                wkPanel.Controls.Add(btn);
            }
            wkPanel.Controls.AddRange(new Control[] { lblWk, lblWkSub, tbWk });

            // Lapis 3: Catatan Khusus Tanggal (Mini Calendar DateTimePicker)
            var dtPanel = new Panel { Location = new Point(leftX, 506), Size = new Size(contentW, 162), BackColor = CardBg };
            var lblDt = new Label { Text = "3. Catatan Khusus Tanggal", Location = new Point(18, 14), AutoSize = true, Font = new Font("Segoe UI", 11f, FontStyle.Bold), ForeColor = TextDark };
            var lblDtSub = new Label { Text = "Hanya berlaku pada tanggal yang dipilih saja, tidak memengaruhi hari lain.", Location = new Point(18, 38), AutoSize = true, Font = new Font("Segoe UI", 8.5f), ForeColor = TextMuted };
            var datePicker = new DateTimePicker
            {
                Location = new Point(18, 64),
                Width = 230,
                Format = DateTimePickerFormat.Long,
                Value = DateTime.Today,
                Font = new Font("Segoe UI", 9.5f)
            };
            DateTime activeDate = DateTime.Today;
            var tbDt = new TextBox { Text = item.GetDateNote(activeDate), Multiline = true, Location = new Point(18, 98), Size = new Size(contentW - 36, 48), Font = new Font("Segoe UI", 10f), BorderStyle = BorderStyle.FixedSingle };
            datePicker.ValueChanged += delegate
            {
                item.SetDateNote(activeDate, tbDt.Text);
                activeDate = datePicker.Value.Date;
                tbDt.Text = item.GetDateNote(activeDate);
            };
            dtPanel.Controls.AddRange(new Control[] { lblDt, lblDtSub, datePicker, tbDt });

            // Bottom Save Bar
            var lblSaved = new Label { Text = "", Location = new Point(leftX, 686), AutoSize = true, Font = new Font("Segoe UI", 9.5f, FontStyle.Bold), ForeColor = WeekColors[1] };
            var btnSaveAll = new Button
            {
                Text = "✓  Simpan Semua Catatan",
                Location = new Point(leftX + contentW - 240, 680),
                Size = new Size(240, 44),
                FlatStyle = FlatStyle.Flat,
                BackColor = WeekColors[1],
                ForeColor = Color.White,
                Font = new Font("Segoe UI", 10.5f, FontStyle.Bold)
            };
            btnSaveAll.FlatAppearance.BorderSize = 0;
            btnSaveAll.Click += delegate
            {
                item.PermanentNote = tbPerm.Text.Trim();
                item.SetWeekdayNote(activeDow, tbWk.Text);
                item.SetDateNote(activeDate, tbDt.Text);
                TrackerStore.Save(_items);
                lblSaved.Text = "Semua catatan berhasil disimpan!";
            };

            _detailPanel.Controls.AddRange(new Control[] { hdrPanel, permPanel, wkPanel, dtPanel, lblSaved, btnSaveAll });
            Controls.Add(_detailPanel);
            _detailPanel.BringToFront();
        }

        private void CloseDetailPanel()
        {
            if (_detailPanel != null)
            {
                Controls.Remove(_detailPanel);
                _detailPanel.Dispose();
                _detailPanel = null;
                _detailHabit = null;
            }
        }

        private void ConfirmDelete(HabitEntry entry)
        {
            if (MessageBox.Show("Hapus \"" + entry.Title + "\"?", "Konfirmasi Hapus", MessageBoxButtons.YesNo, MessageBoxIcon.Question) == DialogResult.Yes)
            {
                _items.Remove(entry);
                TrackerStore.Save(_items);
                Invalidate();
            }
        }

        private void OpenSimpleEditor(HabitEntry existing, bool defaultWeekly)
        {
            using (var dlg = new Form())
            {
                dlg.Text = existing == null ? (defaultWeekly ? "Tambah Tugas" : "Tambah Kebiasaan") : "Edit Item";
                dlg.ClientSize = new Size(340, 160);
                dlg.FormBorderStyle = FormBorderStyle.FixedDialog;
                dlg.StartPosition = FormStartPosition.CenterParent;
                dlg.BackColor = Color.White;

                var tbTitle = new TextBox
                {
                    Text = existing != null ? existing.Title : "",
                    Location = new Point(20, 38),
                    Width = 300,
                    Font = new Font("Segoe UI", 10.5f)
                };
                var chkWeekly = new CheckBox
                {
                    Text = "Tugas Mingguan (bukan checklist harian)",
                    Checked = existing != null ? existing.IsWeeklyTask : defaultWeekly,
                    Location = new Point(20, 72),
                    AutoSize = true
                };
                var btnSave = new Button
                {
                    Text = "Simpan",
                    DialogResult = DialogResult.OK,
                    Location = new Point(220, 110),
                    Width = 100,
                    Height = 34,
                    BackColor = WeekColors[0],
                    ForeColor = Color.White,
                    FlatStyle = FlatStyle.Flat
                };

                dlg.Controls.Add(new Label { Text = "Nama Kebiasaan / Tugas:", Location = new Point(20, 14), AutoSize = true });
                dlg.Controls.Add(tbTitle);
                dlg.Controls.Add(chkWeekly);
                dlg.Controls.Add(btnSave);
                dlg.AcceptButton = btnSave;

                if (dlg.ShowDialog(this) == DialogResult.OK && !string.IsNullOrWhiteSpace(tbTitle.Text))
                {
                    if (existing == null)
                    {
                        int nextId = _items.Count == 0 ? 1 : _items.Max(x => x.Id) + 1;
                        _items.Add(new HabitEntry
                        {
                            Id = nextId,
                            Title = tbTitle.Text.Trim(),
                            IsWeeklyTask = chkWeekly.Checked
                        });
                    }
                    else
                    {
                        existing.Title = tbTitle.Text.Trim();
                        existing.IsWeeklyTask = chkWeekly.Checked;
                    }
                    TrackerStore.Save(_items);
                    Invalidate();
                }
            }
        }

        [STAThread]
        public static void Main()
        {
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            Application.Run(new MainForm());
        }
    }
}
