using System;
using System.IO;
using System.Windows;
using System.Windows.Media;
using System.Windows.Media.Imaging;

namespace BibliaTV.Windows
{
    public partial class ProjectionWindow : Window
    {
        public ProjectionWindow()
        {
            InitializeComponent();
            ApplySettings();
        }

        public void UpdateVerse(string verseText, string citation)
        {
            VerseText.Text = verseText;
            CitationText.Text = citation;
            VerseText.TextDecorations = null;
            VerseText.FontSize = 80;
        }

        public void UpdateCustomText(string verseText, string fontName, double size, bool isUnderline, string bgPath)
        {
            VerseText.Text = verseText;
            CitationText.Text = ""; // Ocultar cita
            
            FontFamily family = new FontFamily("Arial");
            if (fontName.Contains("Atkinson")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Atkinson Hyperlegible");
            else if (fontName.Contains("Roboto")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Roboto");
            else if (fontName.Contains("Lato")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Lato");
            else if (fontName.Contains("Nunito")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Nunito");
            else family = new FontFamily(fontName.Replace(" (Bold)", ""));

            VerseText.FontFamily = family;
            VerseText.FontSize = size;
            VerseText.TextDecorations = isUnderline ? TextDecorations.Underline : null;

            if (!string.IsNullOrEmpty(bgPath) && File.Exists(bgPath))
            {
                BgImage.Source = new BitmapImage(new Uri(bgPath));
                BgImage.Visibility = Visibility.Visible;
            }
        }

        public void ClearText()
        {
            VerseText.Text = "";
            CitationText.Text = "";
        }

        public void ApplySettings()
        {
            string fontName = ProjectionSettings.FontName;
            FontFamily family = new FontFamily("Arial");
            
            if (fontName.Contains("Atkinson")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Atkinson Hyperlegible");
            else if (fontName.Contains("Roboto")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Roboto");
            else if (fontName.Contains("Lato")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Lato");
            else if (fontName.Contains("Nunito")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Nunito");
            else family = new FontFamily(fontName.Replace(" (Bold)", ""));
            
            VerseText.FontFamily = family;
            CitationText.FontFamily = family;
            VerseText.Foreground = ProjectionSettings.TextColor;
            VerseText.TextAlignment = ProjectionSettings.Alignment;

            if (!string.IsNullOrEmpty(ProjectionSettings.BackgroundImagePath) && File.Exists(ProjectionSettings.BackgroundImagePath))
            {
                BgImage.Source = new BitmapImage(new Uri(ProjectionSettings.BackgroundImagePath));
                BgImage.Visibility = Visibility.Visible;
            }
            else
            {
                BgImage.Visibility = Visibility.Collapsed;
            }
        }
    }
}