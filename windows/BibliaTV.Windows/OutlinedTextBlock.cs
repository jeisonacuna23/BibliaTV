using System;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Media;

namespace BibliaTV.Windows
{
    public class OutlinedTextBlock : TextBlock
    {
        public static readonly DependencyProperty OutlineBrushProperty =
            DependencyProperty.Register(
                "OutlineBrush",
                typeof(Brush),
                typeof(OutlinedTextBlock),
                new FrameworkPropertyMetadata(
                    Brushes.Transparent,
                    FrameworkPropertyMetadataOptions.AffectsRender));

        public static readonly DependencyProperty OutlineThicknessProperty =
            DependencyProperty.Register(
                "OutlineThickness",
                typeof(double),
                typeof(OutlinedTextBlock),
                new FrameworkPropertyMetadata(
                    0.0,
                    FrameworkPropertyMetadataOptions.AffectsRender));

        public Brush OutlineBrush
        {
            get { return (Brush)GetValue(OutlineBrushProperty); }
            set { SetValue(OutlineBrushProperty, value); }
        }

        public double OutlineThickness
        {
            get { return (double)GetValue(OutlineThicknessProperty); }
            set { SetValue(OutlineThicknessProperty, value); }
        }

        protected override void OnRender(DrawingContext drawingContext)
        {
            if (!string.IsNullOrEmpty(Text) &&
                OutlineBrush != null &&
                OutlineThickness > 0)
            {
                var formattedText = new FormattedText(
                    Text,
                    System.Globalization.CultureInfo.CurrentUICulture,
                    FlowDirection,
                    new Typeface(FontFamily, FontStyle, FontWeight, FontStretch),
                    FontSize,
                    Foreground,
                    VisualTreeHelper.GetDpi(this).PixelsPerDip);

                formattedText.MaxTextWidth = Math.Max(1, ActualWidth);
                formattedText.MaxTextHeight = Math.Max(1, ActualHeight);
                formattedText.TextAlignment = TextAlignment;
                formattedText.Trimming = TextTrimming.None;

                if (!double.IsNaN(LineHeight) && LineHeight > 0)
                    formattedText.SetLineHeight(LineHeight);

                Geometry geometry = formattedText.BuildGeometry(new Point(0, 0));

                drawingContext.DrawGeometry(
                    null,
                    new Pen(OutlineBrush, OutlineThickness * 2)
                    {
                        LineJoin = PenLineJoin.Round
                    },
                    geometry);
            }

            base.OnRender(drawingContext);
        }
    }
}
