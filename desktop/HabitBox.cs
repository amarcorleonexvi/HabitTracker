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
        public Dictionary<string, string> WeekdayNotes { get; set; } // DayOfWeek.ToString() -> note
        public Dictionary<string, string> DateNotes { get; set; }    // yyyy-MM-dd -> note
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

        private readonly List<HitArea> _hits = new List<HitArea>();

        private class HitArea
        {
            public RectangleF Rect;
            public Action OnClick;
        }

        private readonly Color BgColor = Color.FromArgb(246, 247, 251);
        private readonly Color CardBg = Color.White;
        private readonly Color BorderColor = Color.FromArgb(224, 228, 240);
        private readonly Color TextDark = Color.FromArgb(45, 49, 66);
        private readonly Color TextMuted = Color.FromArgb(123, 128, 154);
        private readonly Color[] WeekColors = {
            Color.FromArgb(114, 181, 216), // W1 Blue
            Color.FromArgb(123, 200, 156), // W2 Green
            Color.FromArgb(232, 141, 158), // W3 Pink
            Color.FromArgb(243, 183, 85),  // W4 Amber
            Color.FromArgb(159, 150, 232)  // W5 Lavender
        };
        private readonly Color Lavender = Color.FromArgb(159, 150, 232);

        public MainForm()
        {
            Text = "Habit Tracker - Kalender & Catatan";
            ClientSize = new Size(1080, 760);
            MinimumSize = new Size(920, 620);
            BackColor = BgColor;
            DoubleBuffered = true;
            StartPosition = FormStartPosition.CenterScreen;

            _items = TrackerStore.Load();
            _profile = TrackerStore.LoadProfile();

            MouseWheel += delegate(object s, MouseEventArgs e)
            {
                _scrollY = Math.Max(0, Math.Min(_maxScroll, _scrollY - e.Delta / 2));
                Invalidate();
            };

            MouseClick += delegate(object s, MouseEventArgs e)
            {
                for (int i = _hits.Count - 1; i >= 0; i--)
                {
                    if (_hits[i].Rect.Contains(e.Location))
                    {
                        _hits[i].OnClick();
                        return;
                    }
                }
            };

            Resize += delegate { Invalidate(); };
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
            var g = e.Graphics;
            g.SmoothingMode = SmoothingMode.AntiAlias;
            g.TextRenderingHint = TextRenderingHint.ClearTypeGridFit;
            _hits.Clear();

            int w = ClientSize.Width;
            int h = ClientSize.Height;
            int pad = 18;
            int y = 16 - _scrollY;

            var daily = _items.Where(x => !x.IsWeeklyTask).ToList();
            var tasks = _items.Where(x => x.IsWeeklyTask).ToList();

            var motRect = new RectangleF(pad, y, w - pad * 2, 66);
            PaintMotivationBar(g, daily, motRect);
            y += 78;

            var hdrRect = new RectangleF(pad, y, w - pad * 2, 108);
            PaintHeaderCard(g, daily, hdrRect);
            y += 122;

            int tableH = 88 + Math.Max(1, daily.Count) * 32 + 14;
            var tableRect = new RectangleF(pad, y, w - pad * 2, tableH);
            PaintDailyTable(g, daily, tableRect);
            y += tableH + 14;

            var wpRect = new RectangleF(pad, y, w - pad * 2, 118);
            PaintWeeklyProgress(g, daily, wpRect);
            y += 132;

            int taskH = 58 + Math.Max(1, tasks.Count) * 34 + 12;
            var taskRect = new RectangleF(pad, y, w - pad * 2, taskH);
            PaintWeeklyTasks(g, tasks, taskRect);
            y += taskH + 24;

            _maxScroll = Math.Max(0, (y + _scrollY) - h);
            if (_scrollY > _maxScroll) _scrollY = _maxScroll;
        }

        private void PaintHeaderCard(Graphics g, List<HabitEntry> daily, RectangleF rect)
        {
            using (var bg = new SolidBrush(CardBg))
            using (var pen = new Pen(BorderColor, 1f))
            {
                DrawUtil.FillRound(g, bg, rect, 14f);
                DrawUtil.DrawRound(g, pen, rect, 14f);
            }

            int daysInMonth = DateTime.DaysInMonth(_currentMonth.Year, _currentMonth.Month);
            using (var tf = new Font("Segoe UI", 15f, FontStyle.Bold))
            using (var mf = new Font("Segoe UI", 9.5f, FontStyle.Bold))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            {
                g.DrawString("HABIT TRACKER", tf, tb, rect.X + 18, rect.Y + 14);
                var prevR = new RectangleF(rect.X + 16, rect.Y + 52, 24, 24);
                var nextR = new RectangleF(rect.X + 186, rect.Y + 52, 24, 24);
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                g.DrawString("<", mf, tb, prevR, sfC);
                g.DrawString(string.Format("{0} ({1} hr)", _currentMonth.ToString("MMM yyyy"), daysInMonth), mf, mb, new RectangleF(rect.X + 40, rect.Y + 52, 146, 24), sfC);
                g.DrawString(">", mf, tb, nextR, sfC);

                _hits.Add(new HitArea { Rect = prevR, OnClick = delegate { _currentMonth = _currentMonth.AddMonths(-1); Invalidate(); } });
                _hits.Add(new HitArea { Rect = nextR, OnClick = delegate { _currentMonth = _currentMonth.AddMonths(1); Invalidate(); } });
            }

            float chartX = rect.X + 235;
            float chartW = rect.Width - 370;
            float chartY = rect.Y + 28;
            float chartH = 62;

            using (var lf = new Font("Segoe UI", 8f, FontStyle.Bold))
            using (var mb = new SolidBrush(TextMuted))
            {
                g.DrawString("DAILY PROGRESS", lf, mb, chartX, rect.Y + 10);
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
                        using (var fb = new SolidBrush(Color.FromArgb(65, Lavender.R, Lavender.G, Lavender.B)))
                            g.FillPath(fb, fillPath);
                    }
                    using (var lp = new Pen(Lavender, 2f))
                        g.DrawLines(lp, pts);
                }
            }

            int totalPossible = Math.Max(1, daily.Count * daysInMonth);
            int pct = daily.Count == 0 ? 0 : (int)Math.Round((double)totalDone * 100 / totalPossible);
            PaintDonut(g, new RectangleF(rect.Right - 96, rect.Y + 18, 72, 72), pct, Lavender);
        }

        private void PaintDailyTable(Graphics g, List<HabitEntry> daily, RectangleF rect)
        {
            using (var bg = new SolidBrush(CardBg))
            using (var pen = new Pen(BorderColor, 1f))
            {
                DrawUtil.FillRound(g, bg, rect, 14f);
                DrawUtil.DrawRound(g, pen, rect, 14f);
            }

            int daysInMonth = DateTime.DaysInMonth(_currentMonth.Year, _currentMonth.Month);
            int totalWeeks = daysInMonth > 28 ? 5 : 4;

            float leftColW = 205f;
            float rightProgW = 100f;
            float gridW = rect.Width - 28 - leftColW - rightProgW;
            float cellStep = gridW / daysInMonth;
            float boxSize = Math.Min(15f, cellStep - 3f);

            using (var hf = new Font("Segoe UI", 10.5f, FontStyle.Bold))
            using (var hintF = new Font("Segoe UI", 8f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            {
                g.DrawString("DAILY HABITS", hf, tb, rect.X + 16, rect.Y + 10);
                g.DrawString("(Klik nama kebiasaan untuk catatan permanen & jadwal harian)", hintF, mb, rect.X + 128, rect.Y + 13);
            }

            var addRect = new RectangleF(rect.Right - 146, rect.Y + 10, 130, 26);
            using (var ab = new SolidBrush(WeekColors[0]))
            using (var af = new Font("Segoe UI", 8.5f, FontStyle.Bold))
            using (var wb = new SolidBrush(Color.White))
            {
                DrawUtil.FillRound(g, ab, addRect, 8f);
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                g.DrawString("+ Kebiasaan", af, wb, addRect, sfC);
            }
            _hits.Add(new HitArea { Rect = addRect, OnClick = delegate { OpenSimpleEditor(null, false); } });

            // Week 1..4/5 Banners + Day-of-week letters + Date numbers
            float gx = rect.X + 14 + leftColW;
            float wy = rect.Y + 42;
            using (var wf = new Font("Segoe UI", 7.5f, FontStyle.Bold))
            using (var df = new Font("Segoe UI", 7f, FontStyle.Bold))
            using (var nf = new Font("Segoe UI", 7f))
            using (var wb = new SolidBrush(Color.White))
            using (var mb = new SolidBrush(TextMuted))
            using (var tb = new SolidBrush(TextDark))
            {
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                for (int wk = 0; wk < totalWeeks; wk++)
                {
                    int startDay = wk * 7;
                    int countInWeek = Math.Min(7, daysInMonth - startDay);
                    if (countInWeek <= 0) continue;

                    var wRect = new RectangleF(gx + startDay * cellStep + 1, wy, countInWeek * cellStep - 2, 17);
                    using (var wbr = new SolidBrush(WeekColors[wk]))
                        DrawUtil.FillRound(g, wbr, wRect, 4f);
                    string wLabel = countInWeek >= 4 ? ("WEEK " + (wk + 1)) : ("W" + (wk + 1));
                    g.DrawString(wLabel, wf, wb, wRect, sfC);

                    for (int d = 0; d < countInWeek; d++)
                    {
                        DateTime date = _currentMonth.AddDays(startDay + d);
                        float cx = gx + (startDay + d) * cellStep;
                        g.DrawString(DayInitialId(date.DayOfWeek), df, mb, new RectangleF(cx, wy + 18, cellStep, 12), sfC);
                        g.DrawString(date.Day.ToString(), nf, tb, new RectangleF(cx, wy + 30, cellStep, 12), sfC);
                    }
                }
            }

            // Habit Rows
            float ry = rect.Y + 90;
            using (var rf = new Font("Segoe UI", 9.5f))
            using (var smf = new Font("Segoe UI", 8f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            using (var delB = new SolidBrush(Color.FromArgb(229, 83, 83)))
            {
                foreach (var item in daily)
                {
                    var nameRect = new RectangleF(rect.X + 16, ry + 4, leftColW - 56, 22);
                    string displayTitle = item.HasAnyNoteForToday() ? (item.Title + " 📝") : item.Title;
                    g.DrawString(displayTitle, rf, tb, nameRect);

                    HabitEntry capItem = item;
                    _hits.Add(new HitArea { Rect = nameRect, OnClick = delegate { OpenNotesDetailDialog(capItem); } });

                    var editR = new RectangleF(rect.X + leftColW - 38, ry + 3, 20, 20);
                    var delR = new RectangleF(rect.X + leftColW - 16, ry + 3, 20, 20);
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
                            ry + 5,
                            boxSize,
                            boxSize
                        );
                        using (var cb = new SolidBrush(done ? WeekColors[wk] : Color.FromArgb(242, 244, 249)))
                        using (var cp = new Pen(done ? WeekColors[wk] : BorderColor, 1f))
                        {
                            DrawUtil.FillRound(g, cb, cRect, 3.5f);
                            DrawUtil.DrawRound(g, cp, cRect, 3.5f);
                        }
                        if (done)
                        {
                            using (var wb = new SolidBrush(Color.White))
                                g.DrawString("✓", smf, wb, cRect, sfC);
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
                                if (!wasDone) _rewardMsg = TrackerStore.AwardCheckIn(_profile);
                                Invalidate();
                            }
                        });
                    }

                    float px = rect.Right - rightProgW - 10;
                    float ratio = (float)rowDone / daysInMonth;
                    var pTrack = new RectangleF(px, ry + 8, 54, 10);
                    using (var ptb = new SolidBrush(Color.FromArgb(236, 239, 247)))
                    using (var pfb = new SolidBrush(Lavender))
                    {
                        DrawUtil.FillRound(g, ptb, pTrack, 5f);
                        if (ratio > 0f) DrawUtil.FillRound(g, pfb, new RectangleF(px, ry + 8, Math.Max(6f, 54f * ratio), 10), 5f);
                    }
                    g.DrawString(string.Format("{0}/{1}", rowDone, daysInMonth), smf, mb, px + 58, ry + 6);

                    ry += 32;
                }
            }
        }

        private void PaintWeeklyProgress(Graphics g, List<HabitEntry> daily, RectangleF rect)
        {
            using (var bg = new SolidBrush(CardBg))
            using (var pen = new Pen(BorderColor, 1f))
            {
                DrawUtil.FillRound(g, bg, rect, 14f);
                DrawUtil.DrawRound(g, pen, rect, 14f);
            }

            using (var hf = new Font("Segoe UI", 10f, FontStyle.Bold))
            using (var tb = new SolidBrush(TextDark))
            {
                g.DrawString("WEEKLY PROGRESS", hf, tb, rect.X + 16, rect.Y + 12);
            }

            int daysInMonth = DateTime.DaysInMonth(_currentMonth.Year, _currentMonth.Month);
            int totalWeeks = daysInMonth > 28 ? 5 : 4;
            float areaW = rect.Width - 200;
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
                float cx = rect.X + 180 + wk * step + (step - 64) / 2f;
                PaintDonut(g, new RectangleF(cx, rect.Y + 18, 64, 64), pct, WeekColors[wk]);

                using (var lf = new Font("Segoe UI", 8.5f, FontStyle.Bold))
                using (var mb = new SolidBrush(TextMuted))
                {
                    var sfC = new StringFormat { Alignment = StringAlignment.Center };
                    g.DrawString("Week " + (wk + 1), lf, mb, new RectangleF(cx - 10, rect.Y + 86, 84, 20), sfC);
                }
            }
        }

        private void PaintWeeklyTasks(Graphics g, List<HabitEntry> tasks, RectangleF rect)
        {
            using (var bg = new SolidBrush(CardBg))
            using (var pen = new Pen(BorderColor, 1f))
            {
                DrawUtil.FillRound(g, bg, rect, 14f);
                DrawUtil.DrawRound(g, pen, rect, 14f);
            }

            int doneCount = tasks.Count(t => t.IsTaskDone());
            using (var hf = new Font("Segoe UI", 10.5f, FontStyle.Bold))
            using (var sf = new Font("Segoe UI", 8.5f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            {
                g.DrawString("TUGAS MINGGUAN", hf, tb, rect.X + 16, rect.Y + 12);
                g.DrawString(string.Format("Selesai {0} / {1}", doneCount, tasks.Count), sf, mb, rect.X + 165, rect.Y + 15);
            }

            var addRect = new RectangleF(rect.Right - 136, rect.Y + 10, 120, 26);
            using (var ab = new SolidBrush(WeekColors[1]))
            using (var af = new Font("Segoe UI", 8.5f, FontStyle.Bold))
            using (var wb = new SolidBrush(Color.White))
            {
                DrawUtil.FillRound(g, ab, addRect, 8f);
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                g.DrawString("+ Tugas", af, wb, addRect, sfC);
            }
            _hits.Add(new HitArea { Rect = addRect, OnClick = delegate { OpenSimpleEditor(null, true); } });

            float ty = rect.Y + 48;
            using (var rf = new Font("Segoe UI", 9.5f))
            using (var rfStrike = new Font("Segoe UI", 9.5f, FontStyle.Strikeout))
            using (var smf = new Font("Segoe UI", 8.5f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            using (var delB = new SolidBrush(Color.FromArgb(229, 83, 83)))
            {
                foreach (var t in tasks)
                {
                    bool done = t.IsTaskDone();
                    var rowR = new RectangleF(rect.X + 14, ty, rect.Width - 28, 28);
                    using (var rbg = new SolidBrush(Color.FromArgb(248, 249, 253)))
                        DrawUtil.FillRound(g, rbg, rowR, 7f);

                    var chkR = new RectangleF(rowR.X + 8, rowR.Y + 5, 18, 18);
                    using (var cb = new SolidBrush(done ? WeekColors[1] : Color.White))
                    using (var cp = new Pen(done ? WeekColors[1] : BorderColor, 1f))
                    {
                        DrawUtil.FillRound(g, cb, chkR, 4f);
                        DrawUtil.DrawRound(g, cp, chkR, 4f);
                    }
                    var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                    if (done)
                    {
                        using (var wb = new SolidBrush(Color.White))
                            g.DrawString("✓", smf, wb, chkR, sfC);
                    }

                    var titleR = new RectangleF(rowR.X + 34, rowR.Y + 5, rowR.Width - 95, 20);
                    string tTitle = t.HasAnyNoteForToday() ? (t.Title + " 📝") : t.Title;
                    g.DrawString(tTitle, done ? rfStrike : rf, done ? mb : tb, titleR);

                    HabitEntry capT = t;
                    _hits.Add(new HitArea { Rect = titleR, OnClick = delegate { OpenNotesDetailDialog(capT); } });

                    var editR = new RectangleF(rowR.Right - 48, rowR.Y + 4, 20, 20);
                    var delR = new RectangleF(rowR.Right - 24, rowR.Y + 4, 20, 20);
                    g.DrawString("✎", smf, mb, editR, sfC);
                    g.DrawString("✕", smf, delB, delR, sfC);

                    _hits.Add(new HitArea { Rect = chkR, OnClick = delegate { capT.ToggleTask(); TrackerStore.Save(_items); Invalidate(); } });
                    _hits.Add(new HitArea { Rect = editR, OnClick = delegate { OpenSimpleEditor(capT, true); } });
                    _hits.Add(new HitArea { Rect = delR, OnClick = delegate { ConfirmDelete(capT); } });

                    ty += 34;
                }
            }
        }

        private void PaintMotivationBar(Graphics g, List<HabitEntry> daily, RectangleF rect)
        {
            using (var bg = new SolidBrush(CardBg))
            using (var pen = new Pen(BorderColor, 1f))
            {
                DrawUtil.FillRound(g, bg, rect, 14f);
                DrawUtil.DrawRound(g, pen, rect, 14f);
            }

            int remaining = daily.Count(h => !h.IsChecked(DateTime.Today));
            string status = (daily.Count > 0 && remaining == 0)
                ? "Target hari ini selesai! Istirahatlah dengan tenang."
                : (_profile.IsFrozenToday()
                    ? "Mode Istirahat aktif hari ini. Streak Anda aman."
                    : string.Format("Tinggal {0} kebiasaan lagi hari ini.", remaining));

            using (var sf = new Font("Segoe UI", 10f, FontStyle.Bold))
            using (var lf = new Font("Segoe UI", 8.5f))
            using (var tb = new SolidBrush(TextDark))
            using (var mb = new SolidBrush(TextMuted))
            using (var gb = new SolidBrush(WeekColors[1]))
            {
                g.DrawString(status, sf, tb, rect.X + 16, rect.Y + 10);
                string sub = string.Format("Level {0}  •  {1} XP", _profile.Level(), _profile.TotalXp);
                if (!string.IsNullOrEmpty(_rewardMsg)) sub = sub + "   |   " + _rewardMsg;
                g.DrawString(sub, lf, string.IsNullOrEmpty(_rewardMsg) ? mb : gb, rect.X + 16, rect.Y + 31);
            }

            // Level progress bar
            var barTrack = new RectangleF(rect.X + 16, rect.Bottom - 12, rect.Width - 160, 5);
            using (var tb = new SolidBrush(Color.FromArgb(233, 236, 245)))
            using (var fb = new SolidBrush(Lavender))
            {
                DrawUtil.FillRound(g, tb, barTrack, 2.5f);
                float prog = _profile.LevelProgress();
                if (prog > 0f) DrawUtil.FillRound(g, fb, new RectangleF(barTrack.X, barTrack.Y, Math.Max(6f, barTrack.Width * prog), 5), 2.5f);
            }

            // Freeze button
            bool frozen = _profile.IsFrozenToday();
            var frRect = new RectangleF(rect.Right - 130, rect.Y + 14, 114, 32);
            using (var fb = new SolidBrush(frozen ? WeekColors[0] : Color.FromArgb(240, 244, 250)))
            using (var ff = new Font("Segoe UI", 8.5f, FontStyle.Bold))
            using (var ftb = new SolidBrush(frozen ? Color.White : TextDark))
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
                        _rewardMsg = "Streak Freeze aktif hari ini!";
                        TrackerStore.SaveProfile(_profile);
                        Invalidate();
                    }
                }
            });
        }

        private void PaintDonut(Graphics g, RectangleF rect, int pct, Color ringColor)
        {
            using (var trackPen = new Pen(Color.FromArgb(233, 236, 245), 7f))
            using (var fillPen = new Pen(ringColor, 7f) { StartCap = LineCap.Round, EndCap = LineCap.Round })
            using (var pf = new Font("Segoe UI", 11f, FontStyle.Bold))
            using (var tb = new SolidBrush(TextDark))
            {
                g.DrawEllipse(trackPen, rect);
                if (pct > 0) g.DrawArc(fillPen, rect, -90f, 360f * (pct / 100f));
                var sfC = new StringFormat { Alignment = StringAlignment.Center, LineAlignment = StringAlignment.Center };
                g.DrawString(pct + "%", pf, tb, rect, sfC);
            }
        }

        private void OpenNotesDetailDialog(HabitEntry item)
        {
            using (var dlg = new Form())
            {
                dlg.Text = "Detail & Catatan - " + item.Title;
                dlg.ClientSize = new Size(460, 460);
                dlg.FormBorderStyle = FormBorderStyle.FixedDialog;
                dlg.StartPosition = FormStartPosition.CenterParent;
                dlg.BackColor = Color.White;

                // 1. Catatan Permanen
                var lblPerm = new Label { Text = "Catatan Permanen (muncul setiap hari, hanya dihapus oleh Anda):", Location = new Point(20, 14), AutoSize = true, Font = new Font("Segoe UI", 9f, FontStyle.Bold), ForeColor = TextDark };
                var tbPerm = new TextBox { Text = item.PermanentNote ?? "", Multiline = true, Location = new Point(20, 36), Size = new Size(420, 62), Font = new Font("Segoe UI", 9.5f) };
                var btnClearPerm = new Button { Text = "Hapus Catatan Permanen", Location = new Point(280, 102), Size = new Size(160, 24), FlatStyle = FlatStyle.Flat, BackColor = Color.FromArgb(255, 235, 235), ForeColor = Color.FromArgb(210, 50, 50) };
                btnClearPerm.Click += delegate { tbPerm.Text = ""; };

                // 2. Jadwal Rutin per Hari (Senin..Minggu - berulang setiap minggu)
                var lblWk = new Label { Text = "Jadwal Harian Berulang (contoh: Senin Upper, Selasa Lower):", Location = new Point(20, 138), AutoSize = true, Font = new Font("Segoe UI", 9f, FontStyle.Bold), ForeColor = TextDark };
                var cbDow = new ComboBox { DropDownStyle = ComboBoxStyle.DropDownList, Location = new Point(20, 162), Width = 140 };
                DayOfWeek[] dows = { DayOfWeek.Monday, DayOfWeek.Tuesday, DayOfWeek.Wednesday, DayOfWeek.Thursday, DayOfWeek.Friday, DayOfWeek.Saturday, DayOfWeek.Sunday };
                foreach (var d in dows) cbDow.Items.Add(DayFullNameId(d));
                int initIdx = Array.IndexOf(dows, DateTime.Today.DayOfWeek);
                if (initIdx < 0) initIdx = 0;

                var tbWk = new TextBox { Multiline = true, Location = new Point(20, 192), Size = new Size(420, 64), Font = new Font("Segoe UI", 9.5f) };
                DayOfWeek activeDow = dows[initIdx];
                tbWk.Text = item.GetWeekdayNote(activeDow);

                cbDow.SelectedIndex = initIdx;
                cbDow.SelectedIndexChanged += delegate
                {
                    item.SetWeekdayNote(activeDow, tbWk.Text);
                    activeDow = dows[cbDow.SelectedIndex];
                    tbWk.Text = item.GetWeekdayNote(activeDow);
                };

                // 3. Catatan Khusus Tanggal Hari Ini
                DateTime today = DateTime.Today;
                var lblDate = new Label { Text = "Catatan Khusus Tanggal " + today.ToString("dd MMM yyyy") + " (hanya hari ini):", Location = new Point(20, 272), AutoSize = true, Font = new Font("Segoe UI", 9f, FontStyle.Bold), ForeColor = TextDark };
                var tbDate = new TextBox { Text = item.GetDateNote(today), Multiline = true, Location = new Point(20, 296), Size = new Size(420, 64), Font = new Font("Segoe UI", 9.5f) };

                var btnSave = new Button
                {
                    Text = "Simpan Semua Catatan",
                    DialogResult = DialogResult.OK,
                    Location = new Point(260, 392),
                    Size = new Size(180, 38),
                    BackColor = WeekColors[1],
                    ForeColor = Color.White,
                    FlatStyle = FlatStyle.Flat,
                    Font = new Font("Segoe UI", 9.5f, FontStyle.Bold)
                };

                dlg.Controls.AddRange(new Control[] { lblPerm, tbPerm, btnClearPerm, lblWk, cbDow, tbWk, lblDate, tbDate, btnSave });
                dlg.AcceptButton = btnSave;

                if (dlg.ShowDialog(this) == DialogResult.OK)
                {
                    item.PermanentNote = tbPerm.Text.Trim();
                    item.SetWeekdayNote(activeDow, tbWk.Text);
                    item.SetDateNote(today, tbDate.Text);
                    TrackerStore.Save(_items);
                    Invalidate();
                }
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
