/**************************************************************************
 * OmegaT - Computer Assisted Translation (CAT) tool
 * with fuzzy matching, translation memory, keyword search,
 * glossaries, and translation leveraging into updated projects.
 *
 * Copyright (C) 2000-2006 Keith Godfrey and Maxym Mykhalchuk
 * 2010 Volker Berlin
 * 2025 Raymond Li
 * Home page: http://www.omegat.org/
 * Support center: http://groups.yahoo.com/group/OmegaT/
 *
 * This file is part of OmegaT.
 *
 * OmegaT is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * OmegaT is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 **************************************************************************/
package com.liraymond04.ass;

import org.omegat.core.Core;
import org.omegat.filters2.AbstractFilter;
import org.omegat.filters2.FilterContext;
import org.omegat.filters2.Instance;
import org.omegat.util.LinebreakPreservingReader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Filter to support Advanced Substation Alpha (.ass) subtitle files.
 * This filter extracts text content from Dialogue lines for translation
 * while preserving the subtitle formatting and timing information.
 *
 * @author Raymond Li
 */
public class AssFilter extends AbstractFilter {

    private static final Pattern DIALOGUE_PATTERN = Pattern.compile("^Dialogue:\\s*");
    private static final String DIALOGUE_PREFIX = "Dialogue:";

    /**
     * Plugin loader.
     */
    public static void loadPlugins() {
        Core.registerFilterClass(AssFilter.class);
    }

    /**
     * Plugin unloader.
     */
    public static void unloadPlugins() {}

    @Override
    public String getFileFormatName() {
        return "Advanced Substation Alpha Filter";
    }

    @Override
    public boolean isSourceEncodingVariable() {
        return true;
    }

    @Override
    public boolean isTargetEncodingVariable() {
        return true;
    }

    @Override
    public Instance[] getDefaultInstances() {
        return new Instance[] {new Instance("*.ass", "UTF-8", "UTF-8"), new Instance("*.ssa", "UTF-8", "UTF-8")};
    }

    @Override
    protected boolean requirePrevNextFields() {
        return true;
    }

    @Override
    protected boolean isFileSupported(BufferedReader reader) {
        LinebreakPreservingReader lbpr = new LinebreakPreservingReader(reader);

        try {
            String line;
            boolean hasScriptInfo = false;
            boolean hasDialogue = false;

            while ((line = lbpr.readLine()) != null) {
                String trimmed = line.trim();

                if (trimmed.equals("[Script Info]") || trimmed.equals("[V4+ Styles]") || trimmed.equals("[Events]")) {
                    hasScriptInfo = true;
                }

                if (trimmed.startsWith(DIALOGUE_PREFIX)) {
                    hasDialogue = true;
                }

                // If we found both markers it's likely an ASS file
                if (hasScriptInfo && hasDialogue) {
                    lbpr.close();
                    return true;
                }
            }
            lbpr.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void processFile(BufferedReader reader, BufferedWriter outfile, FilterContext fc) throws IOException {
        LinebreakPreservingReader lbpr = new LinebreakPreservingReader(reader);
        String line;

        while ((line = lbpr.readLine()) != null) {
            String trimmed = line.trim();

            if (trimmed.isEmpty()) {
                outfile.write(line + lbpr.getLinebreak());
                continue;
            }

            if (trimmed.startsWith(DIALOGUE_PREFIX)) {
                processDialogueLine(line, outfile, lbpr);
                continue;
            }

            // For all other lines (headers, styles, comments, etc.), write as-is
            outfile.write(line + lbpr.getLinebreak());
        }
    }

    /**
     * Process a Dialogue line to extract and translate the text content.
     * ASS Dialogue format: Dialogue: Layer,Start,End,Style,Name,MarginL,MarginR,MarginV,Effect,Text
     *
     * @param line The dialogue line to process
     * @param outfile Writer for the output file
     * @param lbpr Line break preserving reader
     * @throws IOException If an I/O error occurs
     */
    private void processDialogueLine(String line, BufferedWriter outfile, LinebreakPreservingReader lbpr)
            throws IOException {

        String dialogueData = line.substring(DIALOGUE_PREFIX.length()).trim();

        String[] fields = dialogueData.split(",", 10);

        if (fields.length >= 10) {
            String textToTranslate = fields[9];

            if (!textToTranslate.trim().isEmpty()) {
                String translatedText = processEntry(textToTranslate.trim());

                // Reconstruct the dialogue line with translated text
                StringBuilder newLine = new StringBuilder(DIALOGUE_PREFIX + " ");
                for (int i = 0; i < 9; i++) {
                    newLine.append(fields[i]);
                    newLine.append(",");
                }
                newLine.append(translatedText);

                outfile.write(newLine.toString() + lbpr.getLinebreak());
            } else {
                // If no translatable text, write original line
                outfile.write(line + lbpr.getLinebreak());
            }
        } else {
            // Invalid dialogue format, write original line
            outfile.write(line + lbpr.getLinebreak());
        }
    }
}
