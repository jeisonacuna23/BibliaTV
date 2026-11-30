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
            if (fontName.Contains("Atkinson")) VerseText.FontFamily = new FontFamily("pack://application:,,,/Fonts/#Atkinson Hyperlegible");
            else if (fontName.Contains("Roboto")) VerseText.FontFamily = new FontFamily("pack://application:,,,/Fonts/#Roboto");
            else if (fontName.Contains("Listo")) VerseText.FontFamily = new FontFamily("pack://application:,,,/Fonts/#Listo");
            else VerseText.FontFamily = new FontFamily(fontName);
            
            VerseText.FontWeight = FontWeights.Bold;
            CitationText.FontFamily = VerseText.FontFamily;
            CitationText.FontWeight = FontWeights.Bold;

            VerseText.Foreground = ProjectionSettings.TextColor;
            VerseText.TextAlignment = ProjectionSettings.Alignment;
        }
    }
}