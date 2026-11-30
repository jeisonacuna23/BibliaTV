using System.Windows;
using System.Windows.Controls;
using Microsoft.Win32;

namespace BibliaTV.Windows
{
    public partial class SettingsWindow : Window
    {
        private string _selectedBg = "";

        public SettingsWindow()
        {
            InitializeComponent();
            _selectedBg = ProjectionSettings.BackgroundImagePath;
            BgPathText.Text = string.IsNullOrEmpty(_selectedBg) ? "Ninguna" : System.IO.Path.GetFileName(_selectedBg);

            foreach(ComboBoxItem item in FontCombo.Items) if (item.Content.ToString() == ProjectionSettings.FontName) FontCombo.SelectedItem = item;
            foreach(ComboBoxItem item in ColorCombo.Items) if (item.Content.ToString() == ProjectionSettings.GetColorName(ProjectionSettings.TextColor)) ColorCombo.SelectedItem = item;
            foreach(ComboBoxItem item in AlignCombo.Items) if (item.Content.ToString() == ProjectionSettings.GetAlignName(ProjectionSettings.Alignment)) AlignCombo.SelectedItem = item;
            
            if (FontCombo.SelectedIndex == -1) FontCombo.SelectedIndex = 0;
            if (ColorCombo.SelectedIndex == -1) ColorCombo.SelectedIndex = 0;
            if (AlignCombo.SelectedIndex == -1) AlignCombo.SelectedIndex = 0;
        }

        private void SelectBg_Click(object sender, RoutedEventArgs e)
        {
            OpenFileDialog ofd = new OpenFileDialog();
            ofd.Filter = "Imágenes|*.jpg;*.jpeg;*.png;*.bmp";
            if (ofd.ShowDialog() == true)
            {
                _selectedBg = ofd.FileName;
                BgPathText.Text = System.IO.Path.GetFileName(_selectedBg);
            }
        }

        private void Save_Click(object sender, RoutedEventArgs e)
        {
            string font = ((ComboBoxItem)FontCombo.SelectedItem).Content.ToString();
            string color = ((ComboBoxItem)ColorCombo.SelectedItem).Content.ToString();
            string align = ((ComboBoxItem)AlignCombo.SelectedItem).Content.ToString();

            ProjectionSettings.ApplySettings(font, color, align, _selectedBg);
            this.DialogResult = true;
            this.Close();
        }
    }
}