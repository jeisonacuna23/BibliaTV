using System;
using System.IO;
using System.Windows;
using System.Windows.Media;
using System.Text.Json;

namespace BibliaTV.Windows
{
    public class SettingsData
    {
        public string FontName { get; set; } = "Arial";
        public string TextColor { get; set; } = "Blanco";
        public string Alignment { get; set; } = "Centro";
    }

    public static class ProjectionSettings
    {
        public static string FontName = "Arial";
        public static Brush TextColor = Brushes.White;
        public static TextAlignment Alignment = TextAlignment.Center;

        private static string ConfigPath => Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "config.json");

        public static void ApplySettings(string font, string color, string align)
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

            Save();
        }

        public static void Save()
        {
            try
            {
                var data = new SettingsData { FontName = FontName, TextColor = GetColorName(TextColor), Alignment = GetAlignName(Alignment) };
                string json = JsonSerializer.Serialize(data);
                File.WriteAllText(ConfigPath, json);
            }
            catch { }
        }

        public static void Load()
        {
            try
            {
                if (File.Exists(ConfigPath))
                {
                    string json = File.ReadAllText(ConfigPath);
                    var data = JsonSerializer.Deserialize<SettingsData>(json);
                    if (data != null)
                    {
                        ApplySettings(data.FontName, data.TextColor, data.Alignment);
                    }
                }
            }
            catch { }
        }

        private static string GetColorName(Brush b) {
            if (b == Brushes.White) return "Blanco";
            if (b == Brushes.Yellow) return "Amarillo";
            if (b == Brushes.LightGreen) return "Verde Claro";
            if (b == Brushes.Orange) return "Naranja";
            if (b == Brushes.Cyan) return "Cian";
            return "Blanco";
        }

        private static string GetAlignName(TextAlignment a) {
            if (a == TextAlignment.Center) return "Centro";
            if (a == TextAlignment.Left) return "Izquierda";
            if (a == TextAlignment.Right) return "Derecha";
            if (a == TextAlignment.Justify) return "Justificado";
            return "Centro";
        }
    }
}