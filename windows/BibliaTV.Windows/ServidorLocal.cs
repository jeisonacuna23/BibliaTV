using System;
using System.IO;
using System.Linq;
using System.Net;
using System.Net.NetworkInformation;
using System.Net.Sockets;
using System.Security.Cryptography;
using System.Text;
using System.Threading.Tasks;

namespace BibliaTV.Windows
{
    public class ServidorLocal
    {
        private const int Puerto = 47825;
        private TcpListener _listener;
        private TcpClient _clienteActual;
        private volatile bool _activo;
        private string _pin;

        public event Action<string> EstadoCambiado;
        public event Action<string, string, string> InformacionDisponible;
        public event Action<string, string> VersiculoRecibido;

        public void Iniciar()
        {
            if (_activo) return;

            _pin = GenerarPin();
            _listener = new TcpListener(IPAddress.Any, Puerto);
            _listener.Start();
            _activo = true;

            Action<string> estado = EstadoCambiado;
            if (estado != null) estado("Esperando conexión");

            Action<string, string, string> info = InformacionDisponible;
            if (info != null)
                info(ObtenerDireccionIP(), Puerto.ToString(), _pin);

            Task.Run(() => EscucharClientes());
        }

        public void Detener()
        {
            _activo = false;

            try { if (_clienteActual != null) _clienteActual.Close(); }
            catch { }

            try { if (_listener != null) _listener.Stop(); }
            catch { }

            Action<string> estado = EstadoCambiado;
            if (estado != null) estado("Servidor detenido");
        }

        private async Task EscucharClientes()
        {
            while (_activo)
            {
                TcpClient cliente = null;
                try
                {
                    cliente = await _listener.AcceptTcpClientAsync();
                    if (!_activo) break;

                    _clienteActual = cliente;
                    cliente.NoDelay = true;
                    await AtenderCliente(cliente);
                }
                catch (ObjectDisposedException)
                {
                    break;
                }
                catch (SocketException)
                {
                    if (!_activo) break;
                }
                catch (Exception ex)
                {
                    Action<string> estado = EstadoCambiado;
                    if (estado != null) estado("Error: " + ex.Message);
                }
                finally
                {
                    if (cliente != null)
                    {
                        try { cliente.Close(); } catch { }
                    }
                    _clienteActual = null;
                }

                if (_activo)
                {
                    Action<string> estado = EstadoCambiado;
                    if (estado != null) estado("Esperando conexión");
                }
            }
        }

        private async Task AtenderCliente(TcpClient cliente)
        {
            using (NetworkStream stream = cliente.GetStream())
            using (StreamReader lector = new StreamReader(stream, Encoding.UTF8))
            using (StreamWriter escritor = new StreamWriter(stream, new UTF8Encoding(false)))
            {
                escritor.AutoFlush = true;
                await escritor.WriteLineAsync("BIBLIATV|PIN_REQUIRED");

                Task<string> lecturaPin = lector.ReadLineAsync();
                Task limite = Task.Delay(15000);

                Task terminado = await Task.WhenAny(lecturaPin, limite);
                if (terminado != lecturaPin || !_activo)
                    return;

                string respuesta = await lecturaPin;
                if (respuesta == null) return;

                if (!string.Equals(respuesta.Trim(), "PAIR|" + _pin,
                    StringComparison.Ordinal))
                {
                    await escritor.WriteLineAsync("ERROR|PIN");
                    return;
                }

                await escritor.WriteLineAsync("OK|CONECTADO");

                Action<string> estado = EstadoCambiado;
                if (estado != null) estado("Android conectado");

                while (_activo)
                {
                    string mensaje = await lector.ReadLineAsync();
                    if (mensaje == null) break;

                    if (mensaje.Trim() == "PING")
                        await escritor.WriteLineAsync("PONG");
                    else if (mensaje.Trim() == "READY")
                        await escritor.WriteLineAsync("OK|LISTO");

                    else if (mensaje.StartsWith("VERSE|", StringComparison.Ordinal))
                    {
                        string[] partes = mensaje.Split('|');

                        if (partes.Length == 3)
                        {
                            try
                            {
                                string referencia = Encoding.UTF8.GetString(
                                    Convert.FromBase64String(partes[1])
                                );

                                string texto = Encoding.UTF8.GetString(
                                    Convert.FromBase64String(partes[2])
                                );

                                if (!string.IsNullOrWhiteSpace(referencia) &&
                                    !string.IsNullOrWhiteSpace(texto))
                                {
                                    Action<string, string> evento = VersiculoRecibido;
                                    if (evento != null)
                                        evento(referencia, texto);
                                }
                            }
                            catch (FormatException)
                            {
                                Action<string> estadoError = EstadoCambiado;
                                if (estadoError != null)
                                    estadoError("Error: mensaje de proyección no válido.");
                            }
                        }
                    }
                }
            }
        }

        private string GenerarPin()
        {
            byte[] bytes = new byte[4];
            using (RandomNumberGenerator rng = RandomNumberGenerator.Create())
                rng.GetBytes(bytes);

            uint numero = BitConverter.ToUInt32(bytes, 0) % 1000000;
            return numero.ToString("D6");
        }

        private string ObtenerDireccionIP()
        {
            try
            {
                var interfaces = NetworkInterface.GetAllNetworkInterfaces()
                    .Where(n => n.OperationalStatus == OperationalStatus.Up);

                foreach (var nic in interfaces.OrderByDescending(n =>
                    n.GetIPProperties().GatewayAddresses.Any(g =>
                        g.Address.AddressFamily == AddressFamily.InterNetwork)))
                {
                    var ip = nic.GetIPProperties().UnicastAddresses
                        .FirstOrDefault(a =>
                            a.Address.AddressFamily == AddressFamily.InterNetwork &&
                            !IPAddress.IsLoopback(a.Address));

                    if (ip != null) return ip.Address.ToString();
                }
            }
            catch { }

            return "No detectada";
        }
    }
}
