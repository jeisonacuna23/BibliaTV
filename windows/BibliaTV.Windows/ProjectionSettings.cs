using System.Windows;
using System.Windows.Media;

namespace BibliaTV.Windows
{
    public static class ProjectionSettings
    {
        public static string FontName = "Arial";
        public static Brush TextColor = Brushes.White;
        public static TextAlignment Alignment = TextAlignment.Center;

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
        }
    }
}