using System;
using System.IO;
using System.Globalization;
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

        private BitmapImage _cachedBackgroundImage;
        private string _cachedBackgroundPath;

        private double CalculateVerseFontSize(string text)
        {
            if (string.IsNullOrWhiteSpace(text))
                return 80;

            const double maxWidth = 1872.0;
            const double maxHeight = 900.0;

            double minFontSize = 20;
            double maxFontSize = 600;
            double bestFontSize = minFontSize;

            Typeface typeface = new Typeface(
                VerseText.FontFamily,
                FontStyles.Normal,
                FontWeights.Normal,
                FontStretches.Normal);

            double pixelsPerDip = VisualTreeHelper.GetDpi(VerseText).PixelsPerDip;

            for (int i = 0; i < 14; i++)
            {
                double candidate = (minFontSize + maxFontSize) / 2;

                FormattedText formatted = new FormattedText(
                    text,
                    CultureInfo.CurrentUICulture,
                    VerseText.FlowDirection,
                    typeface,
                    candidate,
                    VerseText.Foreground,
                    pixelsPerDip);

                formatted.MaxTextWidth = maxWidth;
                formatted.TextAlignment = VerseText.TextAlignment;
                formatted.LineHeight = candidate * 1.3;

                bool fits =
                    formatted.Height <= maxHeight &&
                    formatted.WidthIncludingTrailingWhitespace <= maxWidth;

                if (fits)
                {
                    bestFontSize = candidate;
                    minFontSize = candidate;
                }
                else
                {
                    maxFontSize = candidate;
                }
            }

            return bestFontSize;
        }

        public void UpdateVerse(string verseText, string citation)
        {
            if (VideoPlayer.Source != null || VideoPlayer.Visibility == Visibility.Visible)
                ReleaseVideo();
            TextCanvas.Visibility = Visibility.Visible;
            
            VerseText.Text = verseText;
            CitationText.Text = citation;
            VerseText.TextDecorations = null;
            VerseText.FontSize = 80;
            VerseText.LineHeight = VerseText.FontSize * 1.3;
            
            // Efectos por defecto para la Biblia
            VerseText.Effect = new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 4, BlurRadius = 6, Opacity = 0.9 };
            VerseText.OutlineBrush = Brushes.Black;
            VerseText.OutlineThickness = 2;
            
            CitationText.Foreground = Brushes.White;
            CitationText.FontFamily = new FontFamily("Arial");
            CitationText.FontWeight = FontWeights.Bold;
            CitationText.Effect = new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 3, BlurRadius = 4, Opacity = 0.8 };

            string backgroundPath = ProjectionSettings.BackgroundImagePath;

            if (!string.IsNullOrEmpty(backgroundPath) && File.Exists(backgroundPath))
            {
                if (_cachedBackgroundImage == null ||
                    !string.Equals(_cachedBackgroundPath, backgroundPath, StringComparison.OrdinalIgnoreCase))
                {
                    _cachedBackgroundImage = LoadImageWithoutLock(backgroundPath);
                    _cachedBackgroundPath = backgroundPath;
                }

                BgImage.Source = _cachedBackgroundImage;
                BgImage.Visibility = Visibility.Visible;
            }
            else
            {
                BgImage.Visibility = Visibility.Collapsed;
            }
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