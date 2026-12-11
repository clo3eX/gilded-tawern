import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPOutputStream;

public class GenerateStructures {
    private static final int TAG_END = 0;
    private static final int TAG_INT = 3;
    private static final int TAG_STRING = 8;
    private static final int TAG_LIST = 9;
    private static final int TAG_COMPOUND = 10;

    private static final int DATA_VERSION = 3465;
    private static final int SIZE_X = 11;
    private static final int SIZE_Y = 7;
    private static final int SIZE_Z = 11;

    public static void main(String[] args) throws IOException {
        Path output = Path.of("src/main/resources/data/gilded_tavern/structures/empty.nbt");
        Files.createDirectories(output.getParent());

        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(
                new GZIPOutputStream(new FileOutputStream(output.toFile()))))) {
            out.writeByte(TAG_COMPOUND);
            writeStringPayload(out, "");

            writeNamedInt(out, "DataVersion", DATA_VERSION);

            writeTagHeader(out, TAG_LIST, "size");
            out.writeByte(TAG_INT);
            out.writeInt(3);
            out.writeInt(SIZE_X);
            out.writeInt(SIZE_Y);
            out.writeInt(SIZE_Z);

            writeTagHeader(out, TAG_LIST, "palette");
            out.writeByte(TAG_COMPOUND);
            out.writeInt(1);
            writeNamedString(out, "Name", "minecraft:air");
            out.writeByte(TAG_END);

            writeTagHeader(out, TAG_LIST, "blocks");
            out.writeByte(TAG_COMPOUND);
            out.writeInt(SIZE_X * SIZE_Y * SIZE_Z);
            for (int y = 0; y < SIZE_Y; y++) {
                for (int z = 0; z < SIZE_Z; z++) {
                    for (int x = 0; x < SIZE_X; x++) {
                        writeTagHeader(out, TAG_LIST, "pos");
                        out.writeByte(TAG_INT);
                        out.writeInt(3);
                        out.writeInt(x);
                        out.writeInt(y);
                        out.writeInt(z);
                        writeNamedInt(out, "state", 0);
                        out.writeByte(TAG_END);
                    }
                }
            }

            writeTagHeader(out, TAG_LIST, "entities");
            out.writeByte(TAG_COMPOUND);
            out.writeInt(0);

            out.writeByte(TAG_END);
        }

        System.out.println("Generated " + output.toAbsolutePath());
    }

    private static void writeTagHeader(DataOutputStream out, int type, String name) throws IOException {
        out.writeByte(type);
        writeStringPayload(out, name);
    }

    private static void writeNamedInt(DataOutputStream out, String name, int value) throws IOException {
        writeTagHeader(out, TAG_INT, name);
        out.writeInt(value);
    }

    private static void writeNamedString(DataOutputStream out, String name, String value) throws IOException {
        writeTagHeader(out, TAG_STRING, name);
        writeStringPayload(out, value);
    }

    private static void writeStringPayload(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        out.writeShort(bytes.length);
        out.write(bytes);
    }
}
