using System;
using System.Windows;
using System.Windows.Media;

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
            ApplySettings();
        }

        public void ApplySettings()
        {
            string fontName = ProjectionSettings.FontName;
            FontFamily family = new FontFamily("Arial");
            
            if (fontName.Contains("Atkinson")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Atkinson Hyperlegible");
            else if (fontName.Contains("Roboto")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Roboto");
            else if (fontName.Contains("Lato")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Lato");
            else family = new FontFamily(fontName);
            
            VerseText.FontFamily = family;
            CitationText.FontFamily = family;

            VerseText.Foreground = ProjectionSettings.TextColor;
            VerseText.TextAlignment = ProjectionSettings.Alignment;
        }
    }
}