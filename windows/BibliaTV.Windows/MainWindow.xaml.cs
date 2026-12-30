using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Runtime.Serialization.Json;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;
using System.Windows.Media;
using System.Windows.Media.Effects;
using System.Windows.Media.Imaging;

namespace BibliaTV.Windows
{
    public partial class MainWindow : Window
    {
        private List<BibliaLibro> libros = new List<BibliaLibro>();
        private int _currentChapter = 1;
        private int _currentVerseIndex = 0;
        private ProjectionWindow _projectionWindow;
        private ServidorLocal _servidorLocal;
        private List<BibliaItem> _currentVerses = new List<BibliaItem>();
        private List<Border> _verseContainers = new List<Border>();
        private BibliaLibro _activeBook = null;

        private bool _isUpdatingQuickSearch = false;
        private string _selectedTextBg = "";
        private string _mediaImagesPath = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "Media", "Images");
        private string _mediaVideosPath = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "Media", "Videos");

        public MainWindow()
        {
            InitializeComponent();
            Microsoft.Win32.SystemEvents.DisplaySettingsChanged += MainWindow_DisplaySettingsChanged;
            this.Closed += MainWindow_Closed;

            Loaded += MainWindow_Loaded;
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

        private void MainWindow_Loaded(object sender, RoutedEventArgs e)
        {
            ProjectionSettings.Load();
            
            if (!Directory.Exists(_mediaImagesPath)) Directory.CreateDirectory(_mediaImagesPath);
            if (!Directory.Exists(_mediaVideosPath)) Directory.CreateDirectory(_mediaVideosPath);
            LoadImageGallery();
            LoadVideoList();

            try
            {
                string ruta = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "Data", "biblia_slim.json");
                if (!File.Exists(ruta)) throw new FileNotFoundException("No se encontró el archivo bíblico.", ruta);

                using (FileStream stream = File.OpenRead(ruta))
                {
                    DataContractJsonSerializer serializer = new DataContractJsonSerializer(typeof(List<BibliaLibro>));
                    libros = (List<BibliaLibro>)serializer.ReadObject(stream);
                }

                BooksList.ItemsSource = libros;
                BooksList.DisplayMemberPath = "Human";
                
                if (libros.Count > 0)
                    BooksList.SelectedIndex = 0;
            }
            catch (Exception ex)
            {
                MessageBox.Show("No se pudo cargar la Biblia.\n\n" + ex.Message, "BibliaTV", MessageBoxButton.OK, MessageBoxImage.Error);
            }
            IniciarServidorAndroid();
        }


        private void IniciarServidorAndroid()
        {
            try
            {
                _servidorLocal = new ServidorLocal();

                _servidorLocal.EstadoCambiado += estado =>
                {
                    Dispatcher.BeginInvoke(new Action(() =>
                    {
                        AndroidStatusText.Text = estado;

                        bool androidConectado = estado == "Android conectado";

                        AndroidStatusText.Foreground =
                            androidConectado ? Brushes.Green :
                            estado.StartsWith("Error") ? Brushes.Red :
                            new SolidColorBrush(Color.FromRgb(178, 106, 0));

                        if (androidConectado)
                            AndroidDetailText.Text =
                                "Teléfono Android emparejado correctamente. Conexión activa.";
                        else if (estado == "Esperando conexión")
                            AndroidDetailText.Text =
                                "Servidor preparado. Esperando que se conecte un teléfono Android.";
                    }));
                };

                _servidorLocal.InformacionDisponible += (ip, puerto, pin) =>
                {
                    Dispatcher.BeginInvoke(new Action(() =>
                    {
                        AndroidIpText.Text = ip;
                        AndroidPortText.Text = puerto;
                        AndroidPinText.Text = pin;
                        AndroidDetailText.Text =
                            "Introduce estos datos en el teléfono para emparejarlo.";
                    }));
                };

                _servidorLocal.VersiculoRecibido += (referencia, texto) =>
                {
                    Dispatcher.BeginInvoke(new Action(() =>
                    {
                        OpenProjectionWindow();

                        if (_projectionWindow != null && _projectionWindow.IsLoaded)
                            _projectionWindow.UpdateVerse(texto, referencia);
                    }));
                };

                _servidorLocal.Iniciar();
                AndroidDetailText.Text =
                    "Servidor preparado. Conecta el teléfono a la misma red Wi-Fi.";
            }
            catch (Exception ex)
            {
                AndroidStatusText.Text = "Error al iniciar";
                AndroidStatusText.Foreground = Brushes.Red;
                AndroidDetailText.Text = ex.Message;
            }
        }

        private void BooksList_SelectionChanged(object sender, SelectionChangedEventArgs e)
        {
            BibliaLibro libro = BooksList.SelectedItem as BibliaLibro;
            if (libro == null || libro.Chapters == null) return;
            _activeBook = libro;

            if (!_isUpdatingQuickSearch) {
                _isUpdatingQuickSearch = true;
                QuickBook.Text = libro.Human;
                QuickBook.ItemsSource = new List<BibliaLibro> { libro };
                QuickChapter.Text = "1";
                QuickVerse.Text = "1";
                _isUpdatingQuickSearch = false;
            }

            ChaptersPanel.Children.Clear();
            TextBlock titleBlock = new TextBlock
            {
                Text = libro.Human,
                Foreground = new SolidColorBrush(Color.FromRgb(23, 43, 77)),
                FontSize = 18,
                FontWeight = FontWeights.SemiBold,
                Margin = new Thickness(0, 0, 15, 8),
                VerticalAlignment = VerticalAlignment.Center
            };
            ChaptersPanel.Children.Add(titleBlock);

            for (int i = 1; i <= libro.Chapters.Count; i++)
            {
                Button btn = new Button
                {
                    Content = i.ToString(),
                    Tag = i,
                    MinWidth = 26,
                    Height = 26,
                    Margin = new Thickness(1),
                    Background = Brushes.White,
                    Foreground = new SolidColorBrush(Color.FromRgb(23, 105, 210)),
                    BorderBrush = new SolidColorBrush(Color.FromRgb(215, 230, 250)),
                    BorderThickness = new Thickness(1),
                    Cursor = Cursors.Hand,
                    FontWeight = FontWeights.SemiBold,
                    FontSize = 12,
                    Padding = new Thickness(0)
                };
                btn.Click += ChapterButton_Click;
                ChaptersPanel.Children.Add(btn);
            }

            _currentChapter = 1;
            _currentVerseIndex = 0;
            UpdateChapterButtonsStyle();
            RenderChapter();
            UpdatePresentationData();
        }

        private void ChapterButton_Click(object sender, RoutedEventArgs e)
        {
            Button btn = sender as Button;
            if (btn != null && btn.Tag is int cap)
            {
                _currentChapter = cap;
                _currentVerseIndex = 0;
                
                if (!_isUpdatingQuickSearch) {
                    _isUpdatingQuickSearch = true;
                    QuickChapter.Text = cap.ToString();
                    QuickVerse.Text = "1";
                    _isUpdatingQuickSearch = false;
                }
                
                UpdateChapterButtonsStyle();
                RenderChapter();
                UpdatePresentationData();
            }
        }

        private void UpdateChapterButtonsStyle()
        {
            foreach (UIElement child in ChaptersPanel.Children)
            {
                if (child is Button btn && btn.Tag is int cap)
                {
                    if (cap == _currentChapter)
                    {
                        btn.Background = new SolidColorBrush(Color.FromRgb(23, 105, 210));
                        btn.Foreground = Brushes.White;
                        btn.BorderBrush = new SolidColorBrush(Color.FromRgb(23, 105, 210));
                    }
                    else
                    {
                        btn.Background = Brushes.White;
                        btn.Foreground = new SolidColorBrush(Color.FromRgb(23, 105, 210));
                        btn.BorderBrush = new SolidColorBrush(Color.FromRgb(215, 230, 250));
                    }
                }
            }
        }

        private void RenderChapter()
        {                                                                     
            BibliaLibro libro = BooksList.SelectedItem as BibliaLibro;
            if (libro == null || _currentChapter < 1 || _currentChapter > libro.Chapters.Count) return;                                           

            ContentPanel.Children.Clear();
            _currentVerses.Clear();
            _verseContainers.Clear();

            foreach (BibliaItem item in libro.Chapters[_currentChapter - 1])
            {                                                                     
                if (item.Type != null && item.Type.StartsWith("heading"))
                {
                    string titulo = UnirLineas(item.Lines);
                    if (!string.IsNullOrWhiteSpace(titulo))
                    {
                        TextBlock heading = new TextBlock
                        {
                            Text = titulo,
                            FontSize = 19,
                            FontWeight = FontWeights.Bold,
                            Foreground = new SolidColorBrush(Color.FromRgb(23, 105, 210)),
                            Margin = new Thickness(0, 12, 0, 14),
                            TextWrapping = TextWrapping.Wrap
                        };
                        ContentPanel.Children.Add(heading);
                    }
                }
                else if (item.Type == "verse")
                {
                    _currentVerses.Add(item);
                    
                    string texto = UnirLineas(item.Lines);                            
                    string numero = item.VerseNumbers != null && item.VerseNumbers.Count > 0
                        ? string.Join(",", item.VerseNumbers)
                        : "";

                    TextBlock verse = new TextBlock                                   
                    {
                        FontSize = 16,
                        Foreground = new SolidColorBrush(Color.FromRgb(23, 43, 77)),
                        TextWrapping = TextWrapping.Wrap,                                 
                        LineHeight = 25,
                        Margin = new Thickness(0, 3, 0, 9),
                        Cursor = Cursors.Hand,
                        Background = Brushes.Transparent,
                        Padding = new Thickness(2)
                    };                                            
                    if (!string.IsNullOrEmpty(numero))
                    {
                        verse.Inlines.Add(new System.Windows.Documents.Run(numero + " ")
                        {
                            FontWeight = FontWeights.Bold,
                            Foreground = new SolidColorBrush(Color.FromRgb(23, 105, 210))
                        });                                                           
                    }

                    verse.Inlines.Add(new System.Windows.Documents.Run(texto));
                    
                    // El texto no intercepta el clic: lo recibe el contenedor completo.
                    verse.IsHitTestVisible = false;

                    Border verseContainer = new Border
                    {
                        Background = Brushes.Transparent,
                        BorderBrush = Brushes.Transparent,
                        BorderThickness = new Thickness(1),
                        CornerRadius = new CornerRadius(5),
                        Padding = new Thickness(5),
                        Cursor = Cursors.Hand,
                        Child = verse
                    };

                    verseContainer.MouseLeftButtonDown += (s, e) =>
                    {
                        int selectedIndex = _currentVerses.IndexOf(item);
                        if (selectedIndex < 0) return;

                        _currentVerseIndex = selectedIndex;

                        if (!_isUpdatingQuickSearch)
                        {
                            _isUpdatingQuickSearch = true;
                            QuickVerse.Text = (_currentVerseIndex + 1).ToString();
                            _isUpdatingQuickSearch = false;
                        }

                        UpdatePresentationData();
                        e.Handled = true;
                    };

                    _verseContainers.Add(verseContainer);
                    ContentPanel.Children.Add(verseContainer);
                }
            }
        }

        private string UnirLineas(List<string> lineas)
        {
            return lineas == null ? "" : string.Join("\n", lineas);
        }
                                                                          
        private void SearchButton_Click(object sender, RoutedEventArgs e) { SearchBible(); }                                                         
        private void SearchBox_KeyDown(object sender, KeyEventArgs e) { if (e.Key == Key.Enter) SearchBible(); }

        private void SearchBible()
        {
            string consulta = SearchBox.Text.Trim();
            if (consulta.Length < 2)
            {
                MessageBox.Show("Escribe al menos dos caracteres para buscar.", "Búsqueda", MessageBoxButton.OK, MessageBoxImage.Information);                                                               
                return;
            }

            ContentPanel.Children.Clear();
            TextBlock titulo = new TextBlock
            {
                Text = "Buscando: " + consulta,
                FontSize = 20,
                FontWeight = FontWeights.Bold,
                Foreground = new SolidColorBrush(Color.FromRgb(23, 105, 210)),                                 
                Margin = new Thickness(0, 0, 0, 16)
            };
            ContentPanel.Children.Add(titulo);

            int encontrados = 0;
            int maxResultados = 200;

            foreach (BibliaLibro libro in libros)
            {
                for (int c = 0; c < libro.Chapters.Count; c++)
                {                                                                     
                    foreach (BibliaItem item in libro.Chapters[c])
                    {                                                                     
                        if (item.Type != "verse") continue;                             
                        string texto = UnirLineas(item.Lines);
                        if (texto.IndexOf(consulta, StringComparison.OrdinalIgnoreCase) < 0) continue;
                                                                                          
                        encontrados++;
                        if (encontrados > maxResultados) continue;
                                                                                          
                        int numero = item.VerseNumbers != null && item.VerseNumbers.Count > 0 ? item.VerseNumbers[0] : 0;

                        Button resultado = new Button
                        {
                            HorizontalContentAlignment = HorizontalAlignment.Left,                                     
                            Background = Brushes.White,
                            BorderBrush = new SolidColorBrush(Color.FromRgb(215, 230, 250)),
                            BorderThickness = new Thickness(1),                               
                            Padding = new Thickness(12, 9, 12, 9),
                            Margin = new Thickness(0, 0, 0, 7),
                            Cursor = Cursors.Hand,                                            
                            Content = libro.Human + " " + (c + 1) + ":" + numero + "\n" + texto,                            
                            Tag = new object[] { libro, c + 1, item }
                        };

                        resultado.Click += SearchResult_Click;
                        ContentPanel.Children.Add(resultado);                         
                    }
                }
            }                                                     
            
            TextBlock total = new TextBlock
            {                                                                     
                Text = encontrados == 0 ? "No se encontraron coincidencias." : "Coincidencias encontradas: " + encontrados + (encontrados > maxResultados ? " (se muestran las primeras " + maxResultados + ")" : ""),
                FontSize = 13,                                                    
                Foreground = Brushes.Gray,
                Margin = new Thickness(0, 0, 0, 12)                           
            };
            ContentPanel.Children.Insert(1, total);
        }                                                         
        
        private void SearchResult_Click(object sender, RoutedEventArgs e)
        {                                                                     
            Button boton = sender as Button;
            if (boton == null) return;
                                                                              
            object[] datos = boton.Tag as object[];
            if (datos == null) return;
                                                                              
            BibliaLibro libro = datos[0] as BibliaLibro;
            int capitulo = (int)datos[1];                         
            BibliaItem verso = datos[2] as BibliaItem;

            BooksList.SelectedItem = libro;
            _currentChapter = capitulo;
            UpdateChapterButtonsStyle();
            RenderChapter();

            _currentVerseIndex = _currentVerses.IndexOf(verso);
            _isUpdatingQuickSearch = true;
            QuickChapter.Text = _currentChapter.ToString();
            QuickVerse.Text = (_currentVerseIndex + 1).ToString();
            _isUpdatingQuickSearch = false;
            UpdatePresentationData();
        }

        private void OnlyNumbers_PreviewTextInput(object sender, TextCompositionEventArgs e)
        {
            if (!char.IsDigit(e.Text, e.Text.Length - 1))
                e.Handled = true;
        }

        private void QuickBook_KeyUp(object sender, KeyEventArgs e)
        {
            if (_isUpdatingQuickSearch) return;

            string txt = QuickBook.Text.ToLower();
            if (string.IsNullOrWhiteSpace(txt)) 
            {
                QuickBook.ItemsSource = libros;
                return;
            }

            var filtered = libros.Where(l => l.Human.ToLower().Contains(txt)).ToList();
            QuickBook.ItemsSource = filtered;
            QuickBook.IsDropDownOpen = true;
        }

        private void QuickBook_DropDownClosed(object sender, EventArgs e)
        {
            if (QuickBook.SelectedItem is BibliaLibro selected)
            {
                _isUpdatingQuickSearch = true;
                BooksList.SelectedItem = selected;
                QuickBook.Text = selected.Human;
                QuickChapter.Text = "1";
                QuickVerse.Text = "1";
                _isUpdatingQuickSearch = false;
            }
        }

        private void QuickBook_KeyDown(object sender, KeyEventArgs e)
        {
            if (e.Key == Key.Enter && QuickBook.SelectedItem is BibliaLibro selected)
            {
                _isUpdatingQuickSearch = true;
                BooksList.SelectedItem = selected;
                QuickBook.Text = selected.Human;
                QuickChapter.Text = "1";
                QuickVerse.Text = "1";
                _isUpdatingQuickSearch = false;
                QuickChapter.Focus();
                e.Handled = true;
            }
        }

        private void QuickVerse_KeyDown(object sender, KeyEventArgs e)
        {
            if (e.Key == Key.Enter)
            {
                if (_activeBook != null && int.TryParse(QuickChapter.Text, out int cap) && cap >= 1 && cap <= _activeBook.Chapters.Count)
                {
                    if (cap != _currentChapter)
                    {
                        _currentChapter = cap;
                        UpdateChapterButtonsStyle();
                        RenderChapter();
                    }
                }

                if (int.TryParse(QuickVerse.Text, out int ver) && ver >= 1 && ver <= _currentVerses.Count)
                {
                    _currentVerseIndex = ver - 1;
                    UpdatePresentationData();
                }
            }
        }

        private void SelectTextBg_Click(object sender, RoutedEventArgs e)
        {
            Microsoft.Win32.OpenFileDialog ofd = new Microsoft.Win32.OpenFileDialog();
            ofd.Filter = "Imágenes|*.jpg;*.jpeg;*.png;*.bmp";
            if (ofd.ShowDialog() == true)
            {
                _selectedTextBg = ofd.FileName;
                TextBgPathText.Text = Path.GetFileName(_selectedTextBg);
            }
        }

        private void ProjectTextButton_Click(object sender, RoutedEventArgs e)
        {
            if (string.IsNullOrWhiteSpace(CustomTextBox.Text)) return;
            OpenProjectionWindow();
            
            string text = CustomTextBox.Text;
            string fontName = (TextFontCombo.SelectedItem as ComboBoxItem)?.Content?.ToString() ?? "Nunito (Bold)";
            string sizeText = (TextSizeCombo.SelectedItem as ComboBoxItem)?.Content?.ToString() ?? "80";
            double fontSize = double.TryParse(sizeText, out double parsedSize) ? parsedSize : 80;
            bool isUnderline = TextUnderlineCheck.IsChecked == true;
            bool hasShadow = TextShadowCheck.IsChecked == true;
            bool hasBorder = TextBorderCheck.IsChecked == true;
            
            string colorName = (TextColorCombo.SelectedItem as ComboBoxItem)?.Content?.ToString() ?? "Blanco";
            Brush color = Brushes.White;
            if (colorName == "Amarillo") color = Brushes.Yellow;
            else if (colorName == "Cian") color = Brushes.Cyan;
            else if (colorName == "Naranja") color = Brushes.Orange;
            else if (colorName == "Verde") color = Brushes.LightGreen;
            
            // Actualizar vista previa local
            LiveVerseText.Text = text;
            LiveCitationText.Text = "";
            
            FontFamily family = new FontFamily("Arial");
            if (fontName.Contains("Atkinson")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Atkinson Hyperlegible");
            else if (fontName.Contains("Roboto")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Roboto");
            else if (fontName.Contains("Lato")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Lato");
            else if (fontName.Contains("Nunito")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Nunito");
            else family = new FontFamily(fontName.Replace(" (Bold)", ""));

            LiveVerseText.FontFamily = family;
            LiveVerseText.FontSize = fontSize;
            LiveVerseText.TextDecorations = isUnderline ? TextDecorations.Underline : null;
            LiveVerseText.Foreground = color;
            
            LiveVerseText.Effect = hasShadow ? new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 5, BlurRadius = 8, Opacity = 0.8 } : null;
            LiveVerseText.OutlineBrush = hasBorder ? Brushes.Black : Brushes.Transparent;
            LiveVerseText.OutlineThickness = hasBorder ? 1.5 : 0;

            if (!string.IsNullOrEmpty(_selectedTextBg) && File.Exists(_selectedTextBg))
            {
                LiveBgImage.Source = LoadImageWithoutLock(_selectedTextBg);
                LiveBgImage.Visibility = Visibility.Visible;
            }
            else LiveBgImage.Visibility = Visibility.Collapsed;

            if (_projectionWindow != null && _projectionWindow.IsLoaded)
            {
                _projectionWindow.UpdateCustomText(text, fontName, fontSize, isUnderline, _selectedTextBg, color, hasShadow, hasBorder);
            }
        }
        
        // --- Lógica de Medios ---
        private void LoadImageGallery()
        {
            ImageGallery.Children.Clear();
            if (!Directory.Exists(_mediaImagesPath)) return;
            
            foreach (var file in Directory.GetFiles(_mediaImagesPath, "*.*").Where(f => f.EndsWith(".jpg") || f.EndsWith(".png") || f.EndsWith(".jpeg") || f.EndsWith(".bmp")))
            {
                var grid = new Grid { Margin = new Thickness(5), Width = 160, Height = 120 };
                
                var btn = new Button { Cursor = Cursors.Hand, Tag = file, Background = Brushes.Transparent, BorderThickness = new Thickness(0) };
                var img = new Image { Source = LoadImageWithoutLock(file), Stretch = Stretch.Uniform };
                btn.Content = img;
                btn.Click += (s, ev) => ProjectImage(file);
                
                var delBtn = new Button { Content = "X", Width = 24, Height = 24, Background = Brushes.Red, Foreground = Brushes.White, FontWeight = FontWeights.Bold, HorizontalAlignment = HorizontalAlignment.Right, VerticalAlignment = VerticalAlignment.Top, Cursor = Cursors.Hand, Tag = file };
                delBtn.Click += DeleteImage_Click;
                
                grid.Children.Add(btn);
                grid.Children.Add(delBtn);
                ImageGallery.Children.Add(grid);
            }
        }

        private void DeleteImage_Click(object sender, RoutedEventArgs e)
        {
            if (MessageBox.Show("¿Eliminar esta imagen?", "Confirmar", MessageBoxButton.YesNo, MessageBoxImage.Warning) == MessageBoxResult.Yes)
            {
                Button deleteButton = sender as Button;
                if (deleteButton == null || deleteButton.Tag == null) return;

                string path = deleteButton.Tag.ToString();

                ImageGallery.Children.Clear();

                if (string.Equals(_selectedTextBg, path, StringComparison.OrdinalIgnoreCase))
                {
                    _selectedTextBg = "";
                    LiveBgImage.Source = null;
                    LiveBgImage.Visibility = Visibility.Collapsed;
                }

                if (File.Exists(path))
                    File.Delete(path);

                LoadImageGallery();
            }
        }

        private void ImportImage_Click(object sender, RoutedEventArgs e)
        {
            Microsoft.Win32.OpenFileDialog ofd = new Microsoft.Win32.OpenFileDialog();
            ofd.Filter = "Imágenes|*.jpg;*.jpeg;*.png;*.bmp";
            if (ofd.ShowDialog() == true)
            {
                string dest = Path.Combine(_mediaImagesPath, Path.GetFileName(ofd.FileName));
                File.Copy(ofd.FileName, dest, true);
                LoadImageGallery();
            }
        }

        private void ProjectImage(string path)
        {
            OpenProjectionWindow();
            
            LiveVerseText.Text = "";
            LiveCitationText.Text = "";
            LiveBgImage.Source = LoadImageWithoutLock(path);
            LiveBgImage.Visibility = Visibility.Visible;
            
            if (_projectionWindow != null && _projectionWindow.IsLoaded) _projectionWindow.ShowImage(path);
        }

        private void LoadVideoList()
        {
            VideoList.Items.Clear();
            if (!Directory.Exists(_mediaVideosPath)) return;
            foreach (var file in Directory.GetFiles(_mediaVideosPath, "*.*").Where(f => f.EndsWith(".mp4") || f.EndsWith(".wmv") || f.EndsWith(".avi")))
            {
                VideoList.Items.Add(Path.GetFileName(file));
            }
        }

        private void ImportVideo_Click(object sender, RoutedEventArgs e)
        {
            Microsoft.Win32.OpenFileDialog ofd = new Microsoft.Win32.OpenFileDialog();
            ofd.Filter = "Videos|*.mp4;*.wmv;*.avi";

            if (ofd.ShowDialog() == true)
            {
                string dest = Path.Combine(_mediaVideosPath, Path.GetFileName(ofd.FileName));

                try
                {
                    if (_projectionWindow != null && _projectionWindow.IsLoaded &&
                        _projectionWindow.IsDisplayingVideo(dest))
                    {
                        _projectionWindow.ReleaseVideo();
                    }

                    File.Copy(ofd.FileName, dest, true);
                    LoadVideoList();
                }
                catch (Exception ex)
                {
                    MessageBox.Show("No se pudo importar el vídeo: " + ex.Message,
                        "Error al importar", MessageBoxButton.OK, MessageBoxImage.Error);
                }
            }
        }

        private void DeleteVideo_Click(object sender, RoutedEventArgs e)
        {
            if (VideoList.SelectedItem == null)
                return;

            if (MessageBox.Show("¿Eliminar este video?", "Confirmar",
                MessageBoxButton.YesNo, MessageBoxImage.Warning) != MessageBoxResult.Yes)
                return;

            string path = Path.Combine(_mediaVideosPath, VideoList.SelectedItem.ToString());

            try
            {
                if (_projectionWindow != null && _projectionWindow.IsLoaded &&
                    _projectionWindow.IsDisplayingVideo(path))
                {
                    _projectionWindow.ReleaseVideo();
                }

                if (File.Exists(path))
                    File.Delete(path);

                LoadVideoList();
            }
            catch (Exception ex)
            {
                MessageBox.Show("No se pudo eliminar el vídeo: " + ex.Message,
                    "Error al eliminar", MessageBoxButton.OK, MessageBoxImage.Error);
            }
        }

        private void VideoList_MouseDoubleClick(object sender, MouseButtonEventArgs e)
        {
            if (VideoList.SelectedItem != null)
            {
                string path = Path.Combine(_mediaVideosPath, VideoList.SelectedItem.ToString());
                OpenProjectionWindow();
                if (_projectionWindow != null && _projectionWindow.IsLoaded) _projectionWindow.PlayVideo(path);
            }
        }

        private void ClearButton_Click(object sender, RoutedEventArgs e)
        {
            LiveVerseText.Text = "";
            LiveCitationText.Text = "";
            NextVerseText.Text = "";
            NextCitationText.Text = "";
            LiveBgImage.Visibility = Visibility.Collapsed;
            NextBgImage.Visibility = Visibility.Collapsed;
            
            LiveVerseText.Effect = null;
            LiveVerseText.OutlineBrush = Brushes.Transparent;
            LiveVerseText.OutlineThickness = 0;
            
            if (_projectionWindow != null && _projectionWindow.IsLoaded)
            {
                _projectionWindow.ClearScreen();
            }
        }

        private void SettingsButton_Click(object sender, RoutedEventArgs e) {
            SettingsWindow sw = new SettingsWindow();
            sw.Owner = this;
            if (sw.ShowDialog() == true) {
                if (_projectionWindow != null && _projectionWindow.IsLoaded) {
                    _projectionWindow.ApplySettings();
                }
                UpdatePresentationData();
            }
        }

        private void ProjectButton_Click(object sender, RoutedEventArgs e) { OpenProjectionWindow(); UpdatePresentationData(); }

        private void MainWindow_DisplaySettingsChanged(object sender, EventArgs e)
        {
            Dispatcher.BeginInvoke(new Action(() =>
            {
                if (_projectionWindow != null && _projectionWindow.IsLoaded)
                    MoveProjectionToBestScreen();
            }));
        }

        private void MainWindow_Closed(object sender, EventArgs e)
        {
            if (_servidorLocal != null)
                _servidorLocal.Detener();

            Microsoft.Win32.SystemEvents.DisplaySettingsChanged -= MainWindow_DisplaySettingsChanged;
        }

        private void MoveProjectionToBestScreen()
        {
            if (_projectionWindow == null || !_projectionWindow.IsLoaded)
                return;

            var screens = System.Windows.Forms.Screen.AllScreens;
            var target = screens.FirstOrDefault(screen => !screen.Primary)
                         ?? screens.FirstOrDefault(screen => screen.Primary);

            if (target == null)
                return;

            _projectionWindow.WindowState = WindowState.Normal;
            _projectionWindow.WindowStartupLocation = WindowStartupLocation.Manual;
            _projectionWindow.Left = target.Bounds.Left;
            _projectionWindow.Top = target.Bounds.Top;
            _projectionWindow.Width = target.Bounds.Width;
            _projectionWindow.Height = target.Bounds.Height;
            _projectionWindow.WindowState = WindowState.Maximized;
        }

        private void OpenProjectionWindow()
        {
            if (_projectionWindow == null || !_projectionWindow.IsLoaded)
            {
                _projectionWindow = new ProjectionWindow();
                _projectionWindow.WindowStartupLocation = WindowStartupLocation.Manual;
                _projectionWindow.WindowState = WindowState.Normal;
                _projectionWindow.Show();
                MoveProjectionToBestScreen();
            }
            else
            {
                MoveProjectionToBestScreen();
                _projectionWindow.Activate();
            }
        }

        private void UpdateVerseSelection()
        {
            if (_currentVerseIndex < 0 || _currentVerseIndex >= _verseContainers.Count)
                return;

            for (int i = 0; i < _verseContainers.Count; i++)
            {
                bool selected = i == _currentVerseIndex;
                Border b = _verseContainers[i];
                b.Background = selected ? new SolidColorBrush(Color.FromRgb(232, 240, 254)) : Brushes.Transparent;
                b.BorderBrush = selected ? new SolidColorBrush(Color.FromRgb(23, 105, 210)) : Brushes.Transparent;
                TextBlock t = b.Child as TextBlock;
                if (t != null)
                    t.Foreground = selected ? new SolidColorBrush(Color.FromRgb(20, 75, 145)) : new SolidColorBrush(Color.FromRgb(23, 43, 77));
            }

            _verseContainers[_currentVerseIndex].BringIntoView();
        }

        private void UpdatePresentationData()
        {
            BibliaLibro libro = BooksList.SelectedItem as BibliaLibro;
            if (libro == null || _currentVerseIndex < 0 || _currentVerseIndex >= _currentVerses.Count) return;

            UpdateVerseSelection();

            // Actualizar En Vivo
            BibliaItem liveItem = _currentVerses[_currentVerseIndex];
            string liveText = liveItem.Lines != null ? string.Join(" ", liveItem.Lines) : "";
            string liveNum = liveItem.VerseNumbers != null && liveItem.VerseNumbers.Count > 0 ? liveItem.VerseNumbers[0].ToString() : "";
            string liveCit = libro.Human + " " + _currentChapter + ":" + liveNum;

            LiveVerseText.Text = liveText;
            LiveCitationText.Text = liveCit;
            
            // Restaurar estilo bíblico por defecto (sombra y borde)
            LiveVerseText.Effect = new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 4, BlurRadius = 6, Opacity = 0.9 };
            LiveVerseText.OutlineBrush = Brushes.Black;
            LiveVerseText.OutlineThickness = 2;
            
            LiveCitationText.Foreground = Brushes.White;
            LiveCitationText.FontFamily = new FontFamily("Arial");
            LiveCitationText.FontWeight = FontWeights.Bold;
            LiveCitationText.Effect = new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 3, BlurRadius = 4, Opacity = 0.8 };

            ApplyStyleToText(LiveVerseText, LiveCitationText);

            if (_projectionWindow != null && _projectionWindow.IsLoaded)
            {
                _projectionWindow.UpdateVerse(liveText, liveCit);
            }

            // Actualizar Siguiente (Previa)
            if (_currentVerseIndex + 1 < _currentVerses.Count)
            {
                BibliaItem nextItem = _currentVerses[_currentVerseIndex + 1];
                string nextText = nextItem.Lines != null ? string.Join(" ", nextItem.Lines) : "";
                string nextNum = nextItem.VerseNumbers != null && nextItem.VerseNumbers.Count > 0 ? nextItem.VerseNumbers[0].ToString() : "";
                string nextCit = libro.Human + " " + _currentChapter + ":" + nextNum;

                NextVerseText.Text = nextText;
                NextCitationText.Text = nextCit;
                
                NextVerseText.Effect = new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 4, BlurRadius = 6, Opacity = 0.9 };
                NextVerseText.OutlineBrush = Brushes.Black;
                NextVerseText.OutlineThickness = 2;
                
                NextCitationText.Foreground = Brushes.White;
                NextCitationText.FontFamily = new FontFamily("Arial");
                NextCitationText.FontWeight = FontWeights.Bold;
                NextCitationText.Effect = new DropShadowEffect { Color = Colors.Black, Direction = 315, ShadowDepth = 3, BlurRadius = 4, Opacity = 0.8 };
                
                ApplyStyleToText(NextVerseText, NextCitationText);
            }
            else
            {
                NextVerseText.Text = "Fin del capítulo";
                NextCitationText.Text = "";
            }
        }

        private void ApplyStyleToText(OutlinedTextBlock textBlock, TextBlock citationBlock)
        {
            string fontName = ProjectionSettings.FontName;
            FontFamily family = new FontFamily("Arial");
            
            if (fontName.Contains("Atkinson")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Atkinson Hyperlegible");
            else if (fontName.Contains("Roboto")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Roboto");
            else if (fontName.Contains("Lato")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Lato");
            else if (fontName.Contains("Nunito")) family = new FontFamily(new Uri("pack://application:,,,/"), "./Fonts/#Nunito");
            else family = new FontFamily(fontName.Replace(" (Bold)", ""));
            
            textBlock.FontFamily = family;
            textBlock.Foreground = ProjectionSettings.TextColor;
            textBlock.TextAlignment = ProjectionSettings.Alignment;

            if (!string.IsNullOrEmpty(ProjectionSettings.BackgroundImagePath) && File.Exists(ProjectionSettings.BackgroundImagePath))
            {
                LiveBgImage.Source = LoadImageWithoutLock(ProjectionSettings.BackgroundImagePath);
                LiveBgImage.Visibility = Visibility.Visible;
                NextBgImage.Source = LiveBgImage.Source;
                NextBgImage.Visibility = Visibility.Visible;
            }
            else
            {
                LiveBgImage.Visibility = Visibility.Collapsed;
                NextBgImage.Visibility = Visibility.Collapsed;
            }
        }

        private void NextVerse_Click(object sender, RoutedEventArgs e)
        {
            if (_currentVerseIndex < _currentVerses.Count - 1)
            {
                _currentVerseIndex++;
                UpdatePresentationData();
                
                if (!_isUpdatingQuickSearch) {
                    _isUpdatingQuickSearch = true;
                    QuickVerse.Text = (_currentVerseIndex + 1).ToString();
                    _isUpdatingQuickSearch = false;
                }
            }
        }

        private void PrevVerse_Click(object sender, RoutedEventArgs e)
        {
            if (_currentVerseIndex > 0)
            {
                _currentVerseIndex--;
                UpdatePresentationData();
                
                if (!_isUpdatingQuickSearch) {
                    _isUpdatingQuickSearch = true;
                    QuickVerse.Text = (_currentVerseIndex + 1).ToString();
                    _isUpdatingQuickSearch = false;
                }
            }
        }

        private void Window_KeyDown(object sender, KeyEventArgs e)
        {
            if (e.Key == Key.Escape)
            {
                ClearButton_Click(null, null);
                e.Handled = true;
            }
            else if (e.Key == Key.Right || e.Key == Key.Down || e.Key == Key.PageDown || e.Key == Key.Space)
            {
                NextVerse_Click(null, null);
                e.Handled = true;
            }
            else if (e.Key == Key.Left || e.Key == Key.Up || e.Key == Key.PageUp)
            {
                PrevVerse_Click(null, null);
                e.Handled = true;
            }
        }
    }
}