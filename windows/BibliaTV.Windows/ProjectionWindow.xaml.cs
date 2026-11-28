using System.Windows;
using System.Windows.Media;

namespace BibliaTV.Windows
{
    public partial class ProjectionWindow : Window
    {
        public ProjectionWindow()
        {
            InitializeComponent();
        }

        public void UpdateVerse(string verseText, string citation)
        {
            VerseText.Text = verseText;
            CitationText.Text = citation;
        }
    }
}