using System.Windows;
using System.Windows.Controls;

namespace BibliaTV.Windows
{
    public partial class SettingsWindow : Window
    {
        public SettingsWindow()
        {
            InitializeComponent();
        }

        private void Save_Click(object sender, RoutedEventArgs e)
        {
            string font = ((ComboBoxItem)FontCombo.SelectedItem).Content.ToString();
            string color = ((ComboBoxItem)ColorCombo.SelectedItem).Content.ToString();
            string align = ((ComboBoxItem)AlignCombo.SelectedItem).Content.ToString();

            ProjectionSettings.ApplySettings(font, color, align);
            this.DialogResult = true;
            this.Close();
        }
    }
}