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

        public void UpdateContent(string location, List<BibliaItem> items)
        {
            ProjectionContent.Children.Clear();

            TextBlock title = new TextBlock
            {
                Text = location,
                Foreground = new SolidColorBrush(Color.FromRgb(255, 215, 0)),
                FontSize = 42,
                FontWeight = FontWeights.Bold,
                Margin = new Thickness(0, 0, 0, 40),
                TextWrapping = TextWrapping.Wrap
            };
            ProjectionContent.Children.Add(title);

            foreach (BibliaItem item in items)
            {
                if (item.Type != null && item.Type.StartsWith("heading"))
                {
                    string titulo = string.Join("\n", item.Lines);
                    if (!string.IsNullOrWhiteSpace(titulo))
                    {
                        TextBlock heading = new TextBlock
                        {
                            Text = titulo,
                            FontSize = 36,
                            FontWeight = FontWeights.Bold,
                            Foreground = new SolidColorBrush(Color.FromRgb(200, 200, 200)),
                            Margin = new Thickness(0, 20, 0, 30),
                            TextWrapping = TextWrapping.Wrap
                        };
                        ProjectionContent.Children.Add(heading);
                    }
                }
                else if (item.Type == "verse")
                {
                    string texto = string.Join(" ", item.Lines);
                    string numero = item.VerseNumbers != null && item.VerseNumbers.Count > 0
                        ? string.Join(",", item.VerseNumbers)
                        : "";

                    TextBlock verse = new TextBlock
                    {
                        FontSize = 36,
                        Foreground = Brushes.White,
                        TextWrapping = TextWrapping.Wrap,
                        LineHeight = 55,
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
    }
}