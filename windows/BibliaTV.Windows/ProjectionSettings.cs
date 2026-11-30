using System;
using System.IO;
using System.Windows;
using System.Windows.Media;

namespace BibliaTV.Windows
{
    public static class ProjectionSettings
    {
        public static string FontName = "Arial";
        public static Brush TextColor = Brushes.White;
        public static TextAlignment Alignment = TextAlignment.Center;
        public static string BackgroundImagePath = "";

        private static string ConfigPath => Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "config.txt");

        public static void ApplySettings(string font, string color, string align, string bgPath)
        {
            FontName = font;
            if (color == "Blanco") TextColor = Brushes.White;
            else if (color == "Amarillo") TextColor = Brushes.Yellow;
            else if (color == "Verde Claro") TextColor = Brushes.LightGreen;
            else if (color == "Naranja") TextColor = Brushes.Orange;
            else if (color == "Cian") TextColor = Brushes.Cyan;

            if (align == "Centro") Alignment = TextAlignment.Center;
            else if (align == "Izquierda") Alignment = TextAlignment.Left;
            else if (align == "Derecha") Alignment = TextAlignment.Right;
            else if (align == "Justificado") Alignment = TextAlignment.Justify;

            BackgroundImagePath = bgPath;
            Save();
        }

        public static void Save()
        {
            try
            {
                File.WriteAllText(ConfigPath, FontName + "|" + GetColorName(TextColor) + "|" + GetAlignName(Alignment) + "|" + BackgroundImagePath);
            }
            catch { }
        }

        public static void Load()
        {
            try
            {
                if (File.Exists(ConfigPath))
                {
                    string[] parts = File.ReadAllText(ConfigPath).Split('|');
                    if (parts.Length >= 3)
                    {
                        ApplySettings(parts[0], parts[1], parts[2], parts.Length > 3 ? parts[3] : "");
                    }
                }
            }
            catch { }
        }

        public static string GetColorName(Brush b) {
            if (b == Brushes.White) return "Blanco";
            if (b == Brushes.Yellow) return "Amarillo";
            if (b == Brushes.LightGreen) return "Verde Claro";
            if (b == Brushes.Orange) return "Naranja";
            if (b == Brushes.Cyan) return "Cian";
            return "Blanco";
        }

        public static string GetAlignName(TextAlignment a) {
            if (a == TextAlignment.Center) return "Centro";
            if (a == TextAlignment.Left) return "Izquierda";
            if (a == TextAlignment.Right) return "Derecha";
            if (a == TextAlignment.Justify) return "Justificado";
            return "Centro";
        }
    }
}