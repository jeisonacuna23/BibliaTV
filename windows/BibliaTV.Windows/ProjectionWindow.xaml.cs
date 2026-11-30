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

        public void ClearScreen()
        {
            VerseText.Text = "";
            CitationText.Text = "";
            BgImage.Visibility = Visibility.Collapsed;
            TextCanvas.Visibility = Visibility.Collapsed;
            VideoPlayer.Stop();
            VideoPlayer.Visibility = Visibility.Collapsed;
        }

        public void UpdateVerse(string verseText, string citation)
        {
            VideoPlayer.Stop();
            VideoPlayer.Visibility = Visibility.Collapsed;
            TextCanvas.Visibility = Visibility.Visible;
            
            VerseText.Text = verseText;
            CitationText.Text = citation;
            VerseText.TextDecorations = null;
            VerseText.FontSize = 80;
            
            if (!string.IsNullOrEmpty(ProjectionSettings.BackgroundImagePath) && File.Exists(ProjectionSettings.BackgroundImagePath))
            {
                BgImage.Source = new BitmapImage(new Uri(ProjectionSettings.BackgroundImagePath));
                BgImage.Visibility = Visibility.Visible;
            }
            else BgImage.Visibility = Visibility.Collapsed;
        }

        public void UpdateCustomText(string verseText, string fontName, double size, bool isUnderline, string bgPath)
        {
            VideoPlayer.Stop();
            VideoPlayer.Visibility = Visibility.Collapsed;
            TextCanvas.Visibility = Visibility.Visible;
            
            VerseText.Text = verseText;
            CitationText.Text = "";
            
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
            else BgImage.Visibility = Visibility.Collapsed;
        }

        public void ShowImage(string imagePath)
        {
            VideoPlayer.Stop();
            VideoPlayer.Visibility = Visibility.Collapsed;
            TextCanvas.Visibility = Visibility.Collapsed;
            
            BgImage.Source = new BitmapImage(new Uri(imagePath));
            BgImage.Visibility = Visibility.Visible;
        }

        public void PlayVideo(string videoPath)
        {
            TextCanvas.Visibility = Visibility.Collapsed;
            BgImage.Visibility = Visibility.Collapsed;
            
            VideoPlayer.Source = new Uri(videoPath);
            VideoPlayer.Visibility = Visibility.Visible;
            VideoPlayer.Play();
        }

        private void VideoPlayer_MediaEnded(object sender, RoutedEventArgs e)
        {
            VideoPlayer.Stop();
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
        }
    }
}