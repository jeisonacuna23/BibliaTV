using System;
using System.IO;
using System.Windows;
using System.Windows.Media;
using System.Windows.Media.Effects;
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

        private BitmapImage LoadImageWithoutLock(string path)
        {
            BitmapImage image = new BitmapImage();
            using (FileStream stream = File.OpenRead(path))
            {
                image.BeginInit();
                image.CacheOption = BitmapCacheOption.OnLoad;
                image.StreamSource = stream;
                image.EndInit();
                image.Freeze();
            }
            return image;
        }

        public void ReleaseVideo()
        {
            VideoPlayer.Stop();
            VideoPlayer.Source = null;
            VideoPlayer.Visibility = Visibility.Collapsed;
            VideoPlayer.UpdateLayout();
        }

        public bool IsDisplayingVideo(string videoPath)
        {
            if (VideoPlayer.Source == null || string.IsNullOrWhiteSpace(videoPath))
                return false;

            try
            {
                return string.Equals(
                    Path.GetFullPath(VideoPlayer.Source.LocalPath),
                    Path.GetFullPath(videoPath),
                    StringComparison.OrdinalIgnoreCase);
            }
            catch
            {
                return false;
            }
        }

        public void ClearScreen()
        {
            VerseText.Text = "";
            CitationText.Text = "";
            BgImage.Visibility = Visibility.Collapsed;
            TextCanvas.Visibility = Visibility.Collapsed;
            ReleaseVideo();
            
            VerseText.Effect = null;
            VerseText.OutlineBrush = Brushes.Transparent;
            VerseText.OutlineThickness = 0;
        }

        private double CalculateVerseFontSize(string text)
        {
            int length = string.IsNullOrWhiteSpace(text) ? 0 : text.Length;

            if (length <= 70) return 120;
            if (length <= 140) return 105;
            if (length <= 230) return 90;
            if (length <= 350) return 78;
            if (length <= 500) return 68;
            if (length <= 700) return 58;
            return 50;
        }

        public void UpdateVerse(string verseText, string citation)
        {
            ReleaseVideo();
            TextCanvas.Visibility = Visibility.Visible;
            
            VerseText.Text = verseText;
            CitationText.Text = citation;
            VerseText.TextDecorations = null;
            VerseText.FontSize = CalculateVerseFontSize(verseText);
            VerseText.LineHeight = VerseText.FontSize * 1.3;
            
            // Efectos por defecto para la Biblia
            VerseText.Effect = new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 4, BlurRadius = 6, Opacity = 0.9 };
            VerseText.OutlineBrush = Brushes.Black;
            VerseText.OutlineThickness = 2;
            
            CitationText.Foreground = Brushes.White;
            CitationText.FontFamily = new FontFamily("Arial");
            CitationText.FontWeight = FontWeights.Bold;
            CitationText.Effect = new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 3, BlurRadius = 4, Opacity = 0.8 };

            if (!string.IsNullOrEmpty(ProjectionSettings.BackgroundImagePath) && File.Exists(ProjectionSettings.BackgroundImagePath))
            {
                BgImage.Source = LoadImageWithoutLock(ProjectionSettings.BackgroundImagePath);
                BgImage.Visibility = Visibility.Visible;
            }
            else BgImage.Visibility = Visibility.Collapsed;
        }

        public void UpdateCustomText(string verseText, string fontName, double size, bool isUnderline, string bgPath, Brush color, bool hasShadow, bool hasBorder)
        {
            ReleaseVideo();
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
            VerseText.LineHeight = size * 1.3;
            VerseText.TextDecorations = isUnderline ? TextDecorations.Underline : null;
            VerseText.Foreground = color;
            
            VerseText.Effect = hasShadow ? new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 5, BlurRadius = 8, Opacity = 0.8 } : null;
            VerseText.OutlineBrush = hasBorder ? Brushes.Black : Brushes.Transparent;
            VerseText.OutlineThickness = hasBorder ? 1.5 : 0;

            if (!string.IsNullOrEmpty(bgPath) && File.Exists(bgPath))
            {
                BgImage.Source = LoadImageWithoutLock(bgPath);
                BgImage.Visibility = Visibility.Visible;
            }
            else BgImage.Visibility = Visibility.Collapsed;
        }

        public void ShowImage(string imagePath)
        {
            ReleaseVideo();
            TextCanvas.Visibility = Visibility.Collapsed;
            
            BgImage.Source = LoadImageWithoutLock(imagePath);
            BgImage.Visibility = Visibility.Visible;
        }

        public void PlayVideo(string videoPath)
        {
            ReleaseVideo();
            TextCanvas.Visibility = Visibility.Collapsed;
            BgImage.Visibility = Visibility.Collapsed;

            VideoPlayer.Source = new Uri(Path.GetFullPath(videoPath));
            VideoPlayer.Visibility = Visibility.Visible;
            VideoPlayer.Play();
        }

        private void VideoPlayer_MediaEnded(object sender, RoutedEventArgs e)
        {
            ReleaseVideo();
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
            VerseText.Foreground = ProjectionSettings.TextColor;
            VerseText.TextAlignment = ProjectionSettings.Alignment;
            
            // Cita Bíblica por defecto
            CitationText.FontFamily = new FontFamily("Arial");
            CitationText.Foreground = Brushes.White;
            CitationText.FontWeight = FontWeights.Bold;
        }
    }
}