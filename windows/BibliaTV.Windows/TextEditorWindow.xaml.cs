using System.Windows;
using System.Windows.Controls;
using Microsoft.Win32;
using System.IO;

namespace BibliaTV.Windows
{
    public partial class TextEditorWindow : Window
    {
        public string TextToProject { get; private set; } = "";
        public string FontName { get; private set; } = "Segoe UI (Bold)";
        public double FontSize { get; private set; } = 80;
        public bool IsUnderline { get; private set; } = false;
        public string BgPath { get; private set; } = "";

        public TextEditorWindow()
        {
            InitializeComponent();
        }

        private void SelectBg_Click(object sender, RoutedEventArgs e)
        {
            OpenFileDialog ofd = new OpenFileDialog();
            ofd.Filter = "Imágenes|*.jpg;*.jpeg;*.png;*.bmp";
            if (ofd.ShowDialog() == true)
            {
                BgPath = ofd.FileName;
                BgPathText.Text = Path.GetFileName(BgPath);
            }
        }

        private void Cancel_Click(object sender, RoutedEventArgs e)
        {
            this.DialogResult = false;
            this.Close();
        }

        private void Project_Click(object sender, RoutedEventArgs e)
        {
            if (!string.IsNullOrWhiteSpace(CustomTextBox.Text))
            {
                TextToProject = CustomTextBox.Text;
                FontName = ((ComboBoxItem)FontCombo.SelectedItem).Content.ToString();
                FontSize = double.Parse(((ComboBoxItem)SizeCombo.SelectedItem).Content.ToString());
                IsUnderline = UnderlineCheck.IsChecked == true;
                this.DialogResult = true;
                this.Close();
            }
        }
    }
}