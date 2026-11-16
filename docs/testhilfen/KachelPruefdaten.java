import de.dhbw.framevault.application.BildAnzeigeService;
import de.dhbw.framevault.domain.*;
import de.dhbw.framevault.infrastructure.*;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import javax.imageio.ImageIO;

public class KachelPruefdaten {
    static final Path ROOT = Path.of("target/kachel-sichtpruefung").toAbsolutePath();
    static final Path DATEN = ROOT.resolve("daten");
    static final AlbumId ALBUM = AlbumId.aus("d0000000-0000-4000-8000-000000000001");
    static PhotoId id(int n) { return PhotoId.aus(String.format("c0000000-0000-4000-8000-%012d",n)); }
    public static void main(String[] args) throws Exception {
        if (args[0].equals("vorbereiten")) {
            if (Files.exists(ROOT)) throw new IllegalStateException("Eigener Testordner existiert schon.");
            Files.createDirectories(ROOT.resolve("originale"));
            var ablage = new DateiBildAblage(DATEN);
            var album = new Album(ALBUM,new AlbumName("Kacheln 01 bis 36"),Instant.parse("2026-11-16T08:00:00Z"));
            Bestand b=Bestand.leer().mitAlbum(album);
            Properties baseline=new Properties();
            for(int i=1;i<=36;i++) {
                String name=String.format("%02d.png",i);
                Path original=ROOT.resolve("originale/"+name);
                BufferedImage image=new BufferedImage(600,320,BufferedImage.TYPE_INT_RGB);
                var g=image.createGraphics();
                for(int y=0;y<320;y+=40) for(int x=0;x<600;x+=40) {
                    g.setColor((x/40+y/40)%2==0 ? Color.getHSBColor((float)i/36,0.8f,0.85f) : Color.WHITE);
                    g.fillRect(x,y,40,40);
                }
                g.dispose(); ImageIO.write(image,"png",original.toFile());
                var hash=Hashing.sha256(original);
                var pfad=ablage.uebernehmen(original,id(i),Bildformat.PNG,hash);
                b=b.mitFoto(new Photo(id(i),ALBUM,pfad,Bildformat.PNG,hash,Files.size(original),name,
                    FotoTitel.aus(String.format("Foto %02d",i)),FotoBeschreibung.aus("Erhaltene Beschreibung "+i),i,album.erstelltAm()));
                merken(baseline,original);
                if(i>1) merken(baseline,DATEN.resolve(pfad.wert()));
            }
            new JsonBestandSpeicher(DATEN).speichern(b);
            merken(baseline,DATEN.resolve("framevault-data.json"));
            try(var writer=Files.newBufferedWriter(ROOT.resolve("baseline.properties"))) { baseline.store(writer,"Kachel-Sichtpruefung, keine NFA-Zeitmessung"); }
        } else if(args[0].equals("fehlt")) {
            pruefen(); Files.move(DATEN.resolve(BildPfad.fuer(id(1),Bildformat.PNG).wert()),ROOT.resolve("gesicherte-erste-kopie.png"));
        } else if(!args[0].equals("pruefen")) throw new IllegalArgumentException();
        pruefen();
    }
    static void merken(Properties p,Path file) throws Exception {
        String name=ROOT.relativize(file).toString();
        p.setProperty(name+".hash",Hashing.sha256(file).hex());
        p.setProperty(name+".zeit",Files.getLastModifiedTime(file).toString());
    }
    static void pruefen() throws Exception {
        Properties p=new Properties();
        try(var reader=Files.newBufferedReader(ROOT.resolve("baseline.properties"))) { p.load(reader); }
        int count=0;
        for(String key:p.stringPropertyNames()) if(key.endsWith(".hash")) {
            String name=key.substring(0,key.length()-5); Path f=ROOT.resolve(name);
            if(!Hashing.sha256(f).hex().equals(p.getProperty(key)) || !Files.getLastModifiedTime(f).toString().equals(p.getProperty(name+".zeit"))) throw new IllegalStateException("Veraendert: "+name);
            count++;
        }
        var dienst=new BildAnzeigeService(new JsonBestandSpeicher(DATEN),new DateiBildAblage(DATEN));
        var bilder=dienst.bilderVon(ALBUM);
        if(bilder.size()!=36 || !bilder.get(29).foto().titel().orElseThrow().wert().equals("Foto 30")) throw new IllegalStateException("Metadaten veraendert.");
        System.out.println("UNVERAENDERTE_KONTROLLDATEIEN="+count+" FOTOS="+bilder.size()+" FOTO_01="+bilder.getFirst().status()+" FOTO_30="+bilder.get(29).status());
    }
}
