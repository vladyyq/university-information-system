package university;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Строит PNG из файла PlantUML (.puml). Библиотека plantuml.jar подключается во время
 * выполнения (рефлексия), поэтому для компиляции проекта она не нужна.
 * Для диаграмм классов/объектов в системе должен быть установлен Graphviz (команда dot).
 */
public class DiagramRenderer {
    public static final Path DEFAULT_JAR = Path.of("lib", "plantuml.jar");

    private final Path jar;

    public DiagramRenderer() { this(DEFAULT_JAR); }
    public DiagramRenderer(Path jar) { this.jar = jar; }

    public boolean isAvailable() { return Files.isRegularFile(jar); }

    /** Рисует PNG рядом с исходным .puml (или в указанный файл). */
    public Path render(Path puml, Path png) throws IOException {
        if (!isAvailable())
            throw new IOException("Не найден " + jar + ". Запустите ./run.sh — он скачает plantuml.jar");
        String source = Files.readString(puml, StandardCharsets.UTF_8);
        System.setProperty("java.awt.headless", "true");
        try (URLClassLoader cl = new URLClassLoader(new URL[]{jar.toUri().toURL()}, DiagramRenderer.class.getClassLoader())) {
            Class<?> readerClass = cl.loadClass("net.sourceforge.plantuml.SourceStringReader");
            Object reader = readerClass.getConstructor(String.class).newInstance(source);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            Object description = readerClass.getMethod("generateImage", OutputStream.class).invoke(reader, bytes);
            if (description == null || bytes.size() == 0)
                throw new IOException("PlantUML не смог построить диаграмму (проверьте синтаксис и наличие Graphviz)");
            if (png.getParent() != null) Files.createDirectories(png.getParent());
            Files.write(png, bytes.toByteArray());
            return png;
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Ошибка PlantUML: " + e, e);
        }
    }

    public Path render(Path puml) throws IOException {
        String n = puml.getFileName().toString();
        String base = n.endsWith(".puml") ? n.substring(0, n.length() - 5) : n;
        Path dir = puml.getParent() == null ? Path.of(".") : puml.getParent();
        return render(puml, dir.resolve(base + ".png"));
    }
}
