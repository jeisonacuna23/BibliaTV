using System.Collections.Generic;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Media;

namespace BibliaTV.Windows
{
    public partial class ProjectionWindow : Window
    {
        public ProjectionWindow()
        {
            InitializeComponent();
        }

        public void UpdateVerse(string location, BibliaItem item)
        {
            ProjectionContent.Children.Clear();

            TextBlock title = new TextBlock
            {
                Text = location,
                Foreground = new SolidColorBrush(Color.FromRgb(255, 215, 0)),
                FontSize = 48,
                FontWeight = FontWeights.Bold,
                Margin = new Thickness(0, 0, 0, 40),
                TextWrapping = TextWrapping.Wrap
            };
            ProjectionContent.Children.Add(title);

            string texto = item.Lines != null ? string.Join(" ", item.Lines) : "";
            string numero = item.VerseNumbers != null && item.VerseNumbers.Count > 0
                ? string.Join(",", item.VerseNumbers)
                : "";

            TextBlock verse = new TextBlock
            {
                FontSize = 56,
                Foreground = Brushes.White,
                TextWrapping = TextWrapping.Wrap,
                LineHeight = 85,
                Margin = new Thickness(0, 0, 0, 20)
            };

            if (!string.IsNullOrEmpty(numero))
            {
                verse.Inlines.Add(new System.Windows.Documents.Run(numero + " ")
                {
                    FontWeight = FontWeights.Bold,
                    Foreground = new SolidColorBrush(Color.FromRgb(255, 215, 0))
                });
            }

            verse.Inlines.Add(new System.Windows.Documents.Run(texto));
            ProjectionContent.Children.Add(verse);
        }
    }
}