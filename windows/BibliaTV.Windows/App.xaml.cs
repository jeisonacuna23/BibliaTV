using System;
using System.Windows;

namespace BibliaTV.Windows
{
    public partial class App : Application
    {
        public App()
        {
            // Atrapa cualquier error grave antes de que la ventana abra
            AppDomain.CurrentDomain.UnhandledException += (s, e) =>
            {
                Exception ex = e.ExceptionObject as Exception;
                MessageBox.Show("Error crítico al iniciar:\n\n" + (ex != null ? ex.ToString() : "Error desconocido"), "BibliaTV - Error", MessageBoxButton.OK, MessageBoxImage.Error);
            };

            // Atrapa errores en la interfaz gráfica
            this.DispatcherUnhandledException += (s, e) =>
            {
                MessageBox.Show("Error en la interfaz:\n\n" + e.Exception.ToString(), "BibliaTV - Error", MessageBoxButton.OK, MessageBoxImage.Error);
                e.Handled = true;
            };
        }
    }
}