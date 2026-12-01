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

        public void ClearScreen()
        {
            VerseText.Text = "";
            CitationText.Text = "";
            BgImage.Visibility = Visibility.Collapsed;
            TextCanvas.Visibility = Visibility.Collapsed;
            VideoPlayer.Stop();
            VideoPlayer.Visibility = Visibility.Collapsed;
            
            VerseText.Effect = null;
            VerseText.OutlineBrush = Brushes.Transparent;
            VerseText.OutlineThickness = 0;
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
            VideoPlayer.Stop();
            VideoPlayer.Visibility = Visibility.Collapsed;
            TextCanvas.Visibility = Visibility.Collapsed;
            
            BgImage.Source = LoadImageWithoutLock(imagePath);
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
            VerseText.Foreground = ProjectionSettings.TextColor;
            VerseText.TextAlignment = ProjectionSettings.Alignment;
            
            // Cita Bíblica por defecto
            CitationText.FontFamily = new FontFamily("Arial");
            CitationText.Foreground = Brushes.White;
            CitationText.FontWeight = FontWeights.Bold;
        }
    }
}