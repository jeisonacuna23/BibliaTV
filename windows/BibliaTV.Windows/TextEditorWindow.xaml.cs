using System.Windows;

namespace BibliaTV.Windows
{
    public partial class TextEditorWindow : Window
    {
        public string TextToProject { get; private set; } = "";

        public TextEditorWindow()
        {
            InitializeComponent();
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
                this.DialogResult = true;
                this.Close();
            }
        }
    }
}