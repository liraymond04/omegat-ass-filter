/**************************************************************************
 * OmegaT - Computer Assisted Translation (CAT) tool
 * with fuzzy matching, translation memory, keyword search,
 * glossaries, and translation leveraging into updated projects.
 *
 * Copyright (C) 2008 Alex Buloichik
 * 2010 Volker Berlin
 * 2025 Raymond Li
 * Home page: http://www.omegat.org/
 * Support center: https://omegat.org/support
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

import org.omegat.core.data.IProject;
import org.omegat.filters.TestFilterBase;

import java.io.File;
import java.util.List;
import java.util.TreeMap;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AssFilterTest extends TestFilterBase {

    @Test
    public void testAssFilterParsing() throws Exception {
        List<String> entries = parse(
                new AssFilter(),
                this.getClass().getResource("/test/data/filters/ass/sample.ass").getFile());
        int i = 0;
        assertEquals("非凡世界", entries.get(i++));
        assertEquals("人类通过服食魔药", entries.get(i++));
        assertEquals("掌握不同的非凡能力", entries.get(i++));
        assertEquals("完成生命层次的晋升", entries.get(i++));
        assertEquals("这二十二条进阶之路", entries.get(i++));
        assertEquals("八从序列九开始", entries.get(i++));
        assertEquals("序列数字越低", entries.get(i++));
    }

    @Test
    public void testTranslate() throws Exception {
        translateText(
                new AssFilter(),
                this.getClass()
                        .getResource("/test/data/filters/ass/sample-translate.ass")
                        .getFile());
    }

    @Test
    public void testIsFileSupported() {
        AssFilter filter = new AssFilter();
        assertTrue(filter.isFileSupported(
                new File(this.getClass()
                        .getResource("/test/data/filters/ass/sample.ass")
                        .getFile()),
                new TreeMap<String, String>(),
                context));
        assertFalse(filter.isFileSupported(
                new File(this.getClass()
                        .getResource("/test/data/filters/text/text1.txt")
                        .getFile()),
                new TreeMap<String, String>(),
                context));
    }

    @Test
    public void testLoad() throws Exception {
        String f =
                this.getClass().getResource("/test/data/filters/ass/sample.ass").getFile();
        IProject.FileInfo fi = loadSourceFiles(new AssFilter(), f);

        checkMultiStart(fi, f);
        checkMulti("非凡世界", null, null, "", "人类通过服食魔药", null);
        checkMulti("人类通过服食魔药", null, null, "非凡世界", "掌握不同的非凡能力", null);
        checkMulti("掌握不同的非凡能力", null, null, "人类通过服食魔药", "完成生命层次的晋升", null);
    }
}
