import java.awt.image.BufferedImage;
import java.io.File;
import java.awt.Color;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class imagenes {
    public static void main(String args[]){
        if(args.length!=1){
            System.out.println("Sintaxis incorrecta. Se ejecuta con java imagenes imagen.png");
        } else {
            int width, height, twidth = 0, theight = 0;
            try{
                width = getTputValue("cols");
                height = getTputValue("lines");
                System.out.println("Terminal -> Width: " + width + ", Height: " + height);
            } catch (Exception e) {
                System.out.println("Error getting terminal size: " + e.getMessage());
                return;
            }
            BufferedImage image = null;
            try {
                File imageFile = new File(args[0]);
                image = ImageIO.read(imageFile);
                twidth = image.getWidth();
                theight = image.getHeight();
                System.out.println("Imagen -> Width: " + twidth + ", Height: " + theight);
            } catch (IOException e) {
                System.out.println("Error reading the image: " + e.getMessage());
                return;
            }
            char [][] pantalla = new char [height][width];
            pantalla = convertirImagenACaracteres(image, width, height, twidth, theight);
            imprimirCaracteres(pantalla);
        }
    }

    public static int getTputValue(String arg) throws Exception {
        Process process = new ProcessBuilder("tput", arg)
                .redirectInput(ProcessBuilder.Redirect.INHERIT)
                .start();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            return Integer.parseInt(reader.readLine().trim());
        }
    }

    public static char [][] convertirImagenACaracteres(BufferedImage image, int width, int height, int twidth, int theight){
        char[] caracteres = {' ', '.', ':', '-', '=', '+', '*', 'x', 'z', 'o', 'a', '#', '%', '@', '$'};
        int [][] adevolver = new int [height][width];
        char [][] adevolverchar = new char[height][width];
        int [][] imagenagris = new int [theight][twidth];
        double xinicio, xfin, yinicio, yfin, suma, pesox, pesoy, area;
        int jmin, jmax, imin, imax;
        double escalax = (double) twidth / width;
        double escalay = (double) theight / height;
        double areatotal = escalax * escalay;

        for(int i=0; i<imagenagris.length; i++)
            for(int j=0; j<imagenagris[0].length; j++){
                Color color = new Color(image.getRGB(j, i), true);

                //luminiscencia ponderada (formula de google)
                imagenagris[i][j] = round(0.299*color.getRed() + 0.587*color.getGreen() + 0.114*color.getBlue());
            }
        
        for(int i=0; i<adevolver.length; i++){
            yinicio = i * escalay;
            yfin = (i + 1) * escalay;
            jmin = floor(yinicio);
            jmax = min(ceil(yfin), theight);
            for(int j=0; j<adevolver[0].length; j++){
                xinicio = j * escalax;
                xfin = (j + 1) * escalax;
                imin = floor(xinicio);
                imax = min(ceil(xfin), twidth);
                suma = 0.0;
                for(int k=jmin; k<jmax; k++) {
                    pesoy = min(k + 1.0, yfin) - max((double)k, yinicio);
                    for(int m=imin; m<imax; m++){
                        pesox = min(m + 1.0, xfin) - max((double) m, xinicio);
                        area = pesox * pesoy;
                        suma += imagenagris[k][m] * area;
                    }
                }
                adevolver[i][j] = round(suma / areatotal);
            }
        }
        for(int i=0; i<adevolver.length; i++)
            for(int j=0; j<adevolver[0].length; j++)
                adevolverchar[i][j] = caracteres[min(round(adevolver[i][j] / 17.0), caracteres.length - 1)];
        return adevolverchar;
    }

    public static void imprimirCaracteres(char [][] imagen){
        for(int i=0; i<imagen.length; i++){
            for(int j=0; j<imagen[0].length; j++)
                System.out.print(imagen[i][j]);
            System.out.println();
        }
    }

    public static int round(double n) {
        boolean esNegativo = n < 0;
        if (esNegativo) {
            n = -n;
        }

        int parteEntera = 0;
        double resto = n;

        while (resto >= 1.0) {
            resto = resto - 1.0;
            parteEntera++;
        }

        if (resto >= 0.5) {
            parteEntera++;
        }

        if (esNegativo) {
            if (resto == 0.5) {
                parteEntera--;
            }
            return -parteEntera;
        }

        return parteEntera;
    }

    public static int min(int a, int b) {
        if (a < b) {
            return a;
        }
        return b;
    }

    public static double min(double a, double b) {
        if (a < b) {
            return a;
        }
        return b;
    }
    
    public static int max(int a, int b) {
        if (a > b) {
            return a;
        }
        return b;
    }

    public static double max(double a, double b) {
        if (a > b) {
            return a;
        }
        return b;
    }

    public static int floor(double n) {
        boolean esNegativo = n < 0;
        if (esNegativo) {
            n = -n;
        }

        int parteEntera = 0;
        double resto = n;

        while (resto >= 1.0) {
            resto = resto - 1.0;
            parteEntera++;
        }

        if (esNegativo) {
            if (resto > 0.0) {
                parteEntera++;
            }
            return -parteEntera;
        }

        return parteEntera;
    }

    public static int ceil(double n) {
        boolean esNegativo = n < 0;
        if (esNegativo) {
            n = -n;
        }

        int parteEntera = 0;
        double resto = n;

        while (resto >= 1.0) {
            resto = resto - 1.0;
            parteEntera++;
        }

        if (esNegativo) {
            return -parteEntera;
        }

        if (resto > 0.0) {
            parteEntera++;
        }

        return parteEntera;
    }
}
