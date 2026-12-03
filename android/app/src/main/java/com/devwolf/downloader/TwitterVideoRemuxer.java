package com.devwolf.downloader;

import org.mp4parser.PropertyBoxParserImpl;
import org.mp4parser.boxes.iso14496.part12.FileTypeBox;
import org.mp4parser.muxer.Movie;
import org.mp4parser.muxer.Track;
import org.mp4parser.muxer.builder.DefaultMp4Builder;
import org.mp4parser.muxer.container.mp4.MovieCreator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.util.Arrays;
import java.util.Properties;

/** Rebuilds the container without relying on the Android reader that rejects some X MP4s. */
final class TwitterVideoRemuxer {
    private TwitterVideoRemuxer() {}

    static File remuxIfNeeded(File source) throws IOException {
        if (!source.getName().endsWith(".mp4")) return source;
        try (RandomAccessFile input = new RandomAccessFile(source, "r")) {
            if (input.length() < 16) return source;
            int boxSize = input.readInt();
            if (boxSize < 16 || boxSize > input.length()
                    || input.readInt() != 0x66747970 || input.readInt() != 0x69736f35) {
                return source; // Only the X variant with an iso5 ftyp.
            }
        }

        loadBoxMapping();
        File destination = File.createTempFile("x-remux-", ".mp4", source.getParentFile());
        boolean complete = false;
        try {
            Movie movie = MovieCreator.build(source.getAbsolutePath());
            try {
                if (movie.getTracks().stream().noneMatch(track -> "vide".equals(track.getHandler()))) {
                    throw new IOException("Nenhuma faixa de vídeo encontrada no MP4 do X");
                }
                DefaultMp4Builder builder = new DefaultMp4Builder() {
                    @Override
                    protected FileTypeBox createFileTypeBox(Movie ignored) {
                        return new FileTypeBox("isom", 512, Arrays.asList("isom", "iso2", "avc1", "mp41"));
                    }
                };
                try (FileOutputStream output = new FileOutputStream(destination)) {
                    builder.build(movie).writeContainer(output.getChannel());
                }
            } finally {
                for (Track track : movie.getTracks()) track.close();
            }
            complete = true;
            return destination;
        } finally {
            if (!complete) destination.delete();
        }
    }

    private static synchronized void loadBoxMapping() throws IOException {
        if (PropertyBoxParserImpl.BOX_MAP_CACHE != null) return;
        // The system class loader on Android cannot see resources packaged in the APK.
        try (InputStream input =
                     TwitterVideoRemuxer.class.getResourceAsStream("/isoparser2-default.properties")) {
            if (input == null) throw new IOException("Mapeamento do leitor MP4 ausente no APK");
            Properties mapping = new Properties();
            mapping.load(input);
            PropertyBoxParserImpl.BOX_MAP_CACHE = mapping;
        }
    }
}
