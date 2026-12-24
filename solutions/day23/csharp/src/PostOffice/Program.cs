using System.Text;
using ChristmasTown.LetterRoute;

Console.OutputEncoding = new UTF8Encoding(false);
var home = Directory.GetCurrentDirectory();
var postOffice = new PostOffice(home, Path.Combine(home, "run"), new SystemTerminal(), Console.Out, Console.Error);
return postOffice.Run(args);
