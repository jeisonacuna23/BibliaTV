using System.Windows;
using System.Windows.Controls;

namespace BibliaTV.Windows
{
    public partial class SettingsWindow : Window
    {
        public SettingsWindow()
        {
            InitializeComponent();
            
            // Cargar valores actuales
            foreach(ComboBoxItem item in FontCombo.Items) if (item.Content.ToString() == ProjectionSettings.FontName) FontCombo.SelectedItem = item;
            foreach(ComboBoxItem item in ColorCombo.Items) if (item.Content.ToString() == ProjectionSettings.GetColorName(ProjectionSettings.TextColor)) ColorCombo.SelectedItem = item;
            foreach(ComboBoxItem item in AlignCombo.Items) if (item.Content.ToString() == ProjectionSettings.GetAlignName(ProjectionSettings.Alignment)) AlignCombo.SelectedItem = item;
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