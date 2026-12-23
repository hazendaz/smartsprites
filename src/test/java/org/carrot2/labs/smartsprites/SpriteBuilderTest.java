/*
 * SPDX-License-Identifier: BSD-3-Clause
 * See LICENSE file for details.
 *
 * Copyright 2021-2026 Hazendaz
 * Copyright (C) 2007-2009, Stanisław Osiński.
 */
package org.carrot2.labs.smartsprites;

import static org.assertj.core.api.Assertions.assertThat;
import static org.carrot2.labs.test.Assertions.assertThat;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.commons.io.FileUtils;
import org.carrot2.labs.smartsprites.SmartSpritesParameters.PngDepth;
import org.carrot2.labs.smartsprites.message.Message;
import org.carrot2.labs.smartsprites.message.Message.MessageLevel;
import org.carrot2.labs.smartsprites.message.Message.MessageType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test cases for {@link SpriteBuilder}. The test cases read/ write files to the directories contained in the test/
 * directory.
 */
class SpriteBuilderTest extends TestWithMemoryMessageSink {

    /** The temporary directory. */
    @TempDir
    private Path temporaryDirectory;

    /** Builder under tests, initialized in {@link #buildSprites(SmartSpritesParameters)}. */
    private SpriteBuilder spriteBuilder;

    /**
     * Instantiates a new sprite builder test.
     */
    SpriteBuilderTest() {
    }

    /**
     * Sets the up headless mode.
     */
    @BeforeEach
    void setUpHeadlessMode() {
        System.setProperty("java.awt.headless", "true");
    }

    /**
     * Test no sprite declarations.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testNoSpriteDeclarations() throws IOException {
        final File testDir = testDir("no-sprite-declarations");

        buildSprites(testDir);

        assertThat(processedCss()).doesNotExist();
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test no sprite references.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testNoSpriteReferences() throws IOException {
        final File testDir = testDir("no-sprite-references");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test target sprite image dir not exists.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testTargetSpriteImageDirNotExists() throws IOException {
        final File testDir = testDir("target-sprite-image-dir-not-exists");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img-sprite/sprite.png")).exists();
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);

        FileUtils.deleteDirectory(testDir.toPath().resolve("img-sprite").toFile());
    }

    /**
     * Test simple horizontal sprite.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testSimpleHorizontalSprite() throws IOException {
        final File testDir = testDir("simple-horizontal-sprite");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(17 + 15 + 48, 47));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test simple horizontal sprite important.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testSimpleHorizontalSpriteImportant() throws IOException {
        final File testDir = testDir("simple-horizontal-sprite-important");
        buildSprites(testDir);

        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(17 + 15 + 48 + 20, 47));
    }

    /**
     * Test layout properties from sprite image directive.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testLayoutPropertiesFromSpriteImageDirective() throws IOException {
        final File testDir = testDir("layout-properties-from-sprite-image-directive");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(17 + 15 + 48 + 3 * (2 + 3), 47 + 5 + 7));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test multiple css files.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testMultipleCssFiles() throws IOException {
        final File testDir = testDir("multiple-css-files");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(css("css/style2-sprite.css")).hasSameTextualContentAs(css("css/style2-expected.css"));
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(17 + 15 + 48, 47));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test large repeat.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testLargeRepeat() throws IOException {
        final File testDir = testDir("large-repeat");
        buildSprites(testDir);

        final String spriteHorizontalPath = "img/sprite-horizontal.png";
        final String spriteVerticalPath = "img/sprite-vertical.png";

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve(spriteHorizontalPath)).exists();
        assertThat(testDir.toPath().resolve(spriteVerticalPath)).exists();
        assertThat(sprite(testDir, spriteHorizontalPath)).hasSize(new Dimension(17 + 15, 16 * 17 /* lcm(16, 17) */));
        assertThat(sprite(testDir, spriteVerticalPath)).hasSize(new Dimension(15 * 17 /* lcm(15, 17) */, 17 + 16));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test missing images.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testMissingImages() throws IOException {
        final File testDir = testDir("missing-images");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(18, 17 + 6 + 5));

        // The unsatisfied sprite references are not removed from the output
        // file, hence we have two warnings
        assertThat(messages).contains(
                new Message(Message.MessageLevel.WARN, Message.MessageType.CANNOT_NOT_LOAD_IMAGE,
                        testDir.toPath().resolve("css/style.css").toString(), 22,
                        testDir.toPath().resolve("img/logo.png").toString(), "Can't read input file!"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.CANNOT_NOT_LOAD_IMAGE,
                        testDir.toPath().resolve("css/style-expected.css").toString(), 22,
                        testDir.toPath().resolve("img/logo.png").toString(), "Can't read input file!"));
    }

    /**
     * Test unsupported individual image format.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testUnsupportedIndividualImageFormat() throws IOException {
        final File testDir = testDir("unsupported-image-format");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img/sprite.png")).doesNotExist();

        assertThat(messages).contains(
                new Message(Message.MessageLevel.WARN, Message.MessageType.UNSUPPORTED_INDIVIDUAL_IMAGE_FORMAT,
                        testDir.toPath().resolve("css/style.css").toString(), 15,
                        testDir.toPath().resolve("img/web.iff").toString()));
    }

    /**
     * Test svg individual image format.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testSvgIndividualImageFormat() throws IOException {
        final File testDir = testDir("svg-image-format");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(24, 12));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test jpeg sprite output.
     *
     * @throws IOException
     *             the io exception
     */
    @Test
    void testJpegSpriteOutput() throws IOException {
        final File testDir = testDir("simple-horizontal-sprite");
        final File css = testDir.toPath().resolve("css/style.css").toFile();
        final String original = java.nio.file.Files.readString(css.toPath());
        java.nio.file.Files.writeString(css.toPath(), original.replace("sprite.png", "sprite.jpg"));

        buildSprites(testDir);

        assertThat(testDir.toPath().resolve("img/sprite.jpg")).exists();
        assertThat(javax.imageio.ImageIO.read(testDir.toPath().resolve("img/sprite.jpg").toFile()).getType())
                .isEqualTo(BufferedImage.TYPE_3BYTE_BGR);
    }

    /**
     * Test unsupported sprite properties.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testUnsupportedSpriteProperties() throws IOException {
        final File testDir = testDir("unsupported-sprite-properties");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(48, 16 + 17 + 47));

        final String styleCssPath = testDir.toPath().resolve("css/style.css").toString();
        assertThat(messages).isEquivalentTo(Message.MessageLevel.WARN,
                new Message(Message.MessageLevel.WARN, Message.MessageType.UNSUPPORTED_PROPERTIES_FOUND, styleCssPath,
                        11, "sprites-layout"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.UNSUPPORTED_PROPERTIES_FOUND, styleCssPath,
                        21, "sprites-margin-top"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.UNSUPPORTED_PROPERTIES_FOUND, styleCssPath,
                        25, "sprites-alignment"));
    }

    /**
     * Test overriding css properties.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testOverridingCssProperties() throws IOException {
        final File testDir = testDir("overriding-css-properties");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(17 + 15 + 48, 47));

        final String styleCssPath = testDir.toPath().resolve("css/style.css").toString();
        assertThat(messages).isEquivalentTo(Message.MessageLevel.WARN,
                new Message(Message.MessageLevel.WARN, Message.MessageType.OVERRIDING_PROPERTY_FOUND, styleCssPath, 17,
                        "background-image", 16),
                new Message(Message.MessageLevel.WARN, Message.MessageType.OVERRIDING_PROPERTY_FOUND, styleCssPath, 28,
                        "background-position", 27));
    }

    /**
     * Test absolute image url.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testAbsoluteImageUrl() throws IOException {
        final File testDir = testDir("absolute-image-url");
        final File documentRootDir = testDir("absolute-image-url/absolute-path");
        buildSprites(filesystemSmartSpritesParameters(testDir, null, documentRootDir, MessageLevel.INFO,
                SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX, SmartSpritesParameters.DEFAULT_SPRITE_PNG_DEPTH,
                SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        final File spriteFile = documentRootDir.toPath().resolve("img/sprite.png").toFile();
        assertThat(spriteFile).exists();
        assertThat(ImageIO.read(spriteFile)).hasSize(new Dimension(17, 17));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);

        org.carrot2.util.FileUtils.deleteThrowingExceptions(spriteFile);
    }

    /**
     * Test non default output dir.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testNonDefaultOutputDir() throws IOException {
        final File testDir = testDir("non-default-output-dir");
        final File documentRootDir = testDir("non-default-output-dir");
        final File outputDir = testDir("non-default-output-dir/output-dir");
        org.carrot2.util.FileUtils.mkdirsThrowingExceptions(outputDir);
        buildSprites(filesystemSmartSpritesParameters(testDir, outputDir, documentRootDir, MessageLevel.INFO,
                SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX, SmartSpritesParameters.DEFAULT_SPRITE_PNG_DEPTH,
                SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());

        final File absoluteSpriteFile = documentRootDir.toPath().resolve("img/absolute.png").toFile();
        assertThat(absoluteSpriteFile).exists();
        assertThat(ImageIO.read(absoluteSpriteFile)).hasSize(new Dimension(17, 17));

        final File relativeSpriteFile = outputDir.toPath().resolve("img/relative.png").toFile();
        assertThat(relativeSpriteFile).exists();
        assertThat(ImageIO.read(relativeSpriteFile)).hasSize(new Dimension(15, 16));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);

        FileUtils.deleteDirectory(outputDir);
        org.carrot2.util.FileUtils.deleteThrowingExceptions(absoluteSpriteFile);
    }

    /**
     * Test scaled sprite image.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testScaledSpriteImage() throws IOException {
        final File testDir = testDir("scaled-sprite");
        final File documentRootDir = testDir("scaled-sprite");
        buildSprites(filesystemSmartSpritesParameters(testDir, null, documentRootDir, MessageLevel.INFO,
                SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX, SmartSpritesParameters.DEFAULT_SPRITE_PNG_DEPTH,
                SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());

        final File absoluteSpriteFile = documentRootDir.toPath().resolve("img/absolute.png").toFile();
        assertThat(absoluteSpriteFile).exists();
        assertThat(ImageIO.read(absoluteSpriteFile)).hasSize(new Dimension(17, 17));

        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);

        org.carrot2.util.FileUtils.deleteThrowingExceptions(absoluteSpriteFile);
    }

    /**
     * Test fractional scaled sprite image.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testFractionalScaledSpriteImage() throws IOException {
        final File testDir = testDir("scaled-sprite-fractional");
        final File documentRootDir = testDir("scaled-sprite-fractional");
        buildSprites(filesystemSmartSpritesParameters(testDir, null, documentRootDir, MessageLevel.INFO,
                SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX, SmartSpritesParameters.DEFAULT_SPRITE_PNG_DEPTH,
                SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());

        final File absoluteSpriteFile = documentRootDir.toPath().resolve("img/absolute.png").toFile();
        assertThat(absoluteSpriteFile).exists();
        assertThat(ImageIO.read(absoluteSpriteFile)).hasSize(new Dimension(17, 17));

        assertThat(messages).isEquivalentTo(Message.MessageLevel.WARN,
                new Message(Message.MessageLevel.WARN, Message.MessageType.IMAGE_FRACTIONAL_SCALE_VALUE, null, 15,
                        "../img/web.gif", 8.5f, 8.5f),
                new Message(Message.MessageLevel.WARN, Message.MessageType.FRACTIONAL_SCALE_VALUE, null, 15, "absolute",
                        8.5f, 8.5f));

        org.carrot2.util.FileUtils.deleteThrowingExceptions(absoluteSpriteFile);
    }

    /**
     * Test css output dir.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testCssOutputDir() throws IOException {
        final File testDir = testDir("css-output-dir");
        final File rootDir = testDir.toPath().resolve("css/sprite").toFile().getCanonicalFile();
        final File outputDir = testDir("css-output-dir/output-dir/css");
        org.carrot2.util.FileUtils.mkdirsThrowingExceptions(outputDir);
        buildSprites(filesystemSmartSpritesParameters(rootDir, outputDir, null, MessageLevel.INFO,
                SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX, SmartSpritesParameters.DEFAULT_SPRITE_PNG_DEPTH,
                SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));

        assertThat(processedCss(rootDir.toPath().resolve("style.css").toFile()))
                .hasSameTextualContentAs(rootDir.toPath().resolve("style-expected.css").toFile());

        final File relativeSpriteFile = outputDir.toPath().resolve("../img/relative.png").toFile();
        assertThat(relativeSpriteFile).exists();
        assertThat(ImageIO.read(relativeSpriteFile)).hasSize(new Dimension(17 + 15, 17));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);

        FileUtils.deleteDirectory(outputDir.getParentFile());
    }

    /**
     * Test repeated image references.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testRepeatedImageReferences() throws IOException {
        final File testDir = testDir("repeated-image-references");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(17 + 19, 19));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test indexed color.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testIndexedColor() throws IOException {
        final File testDir = testDir("indexed-color");
        buildSprites(testDir);

        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-bit-alpha.gif")).isIndexedColor()
                .hasBitAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-bit-alpha.png")).isIndexedColor()
                .hasBitAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-full-alpha.png")).isDirectColor()
                .hasTrueAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-many-colors.png")).isDirectColor()
                .doesNotHaveAlpha();

        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test indexed forced direct color.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testIndexedForcedDirectColor() throws IOException {
        final File testDir = testDir("indexed-color");
        buildSprites(filesystemSmartSpritesParameters(testDir, null, null, MessageLevel.INFO,
                SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX, PngDepth.DIRECT,
                SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));

        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-bit-alpha.gif")).isIndexedColor()
                .hasBitAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-bit-alpha.png")).isDirectColor()
                .hasBitAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-full-alpha.png")).isDirectColor()
                .hasTrueAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-many-colors.png")).isDirectColor()
                .doesNotHaveAlpha();

        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test indexed forced indexed color.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testIndexedForcedIndexedColor() throws IOException {
        final File testDir = testDir("indexed-color");
        buildSprites(filesystemSmartSpritesParameters(testDir, null, null, MessageLevel.INFO,
                SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX, PngDepth.INDEXED,
                SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));

        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-bit-alpha.gif")).isIndexedColor()
                .hasBitAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-bit-alpha.png")).isIndexedColor()
                .hasBitAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-full-alpha.png")).isIndexedColor()
                .hasBitAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-many-colors.png")).isIndexedColor()
                .doesNotHaveAlpha();

        assertThat(messages).isEquivalentTo(Message.MessageLevel.WARN,
                new Message(Message.MessageLevel.WARN, Message.MessageType.ALPHA_CHANNEL_LOSS_IN_INDEXED_COLOR, null,
                        32, "full-alpha"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.USING_WHITE_MATTE_COLOR_AS_DEFAULT, null, 32,
                        "full-alpha"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.TOO_MANY_COLORS_FOR_INDEXED_COLOR, null, 39,
                        "many-colors", 293, 255));
    }

    /**
     * Test matte color.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testMatteColor() throws IOException {
        final File testDir = testDir("matte-color");
        buildSprites(testDir);

        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-bit-alpha.png")).isIndexedColor()
                .hasBitAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-full-alpha-m1.png")).isDirectColor()
                .hasTrueAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-full-alpha-m2.png")).isDirectColor()
                .hasTrueAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-full-alpha-m3.png")).isDirectColor()
                .hasTrueAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-many-colors.png")).isDirectColor()
                .doesNotHaveAlpha();

        assertThat(messages).isEquivalentTo(Message.MessageLevel.WARN,
                new Message(Message.MessageLevel.WARN, Message.MessageType.IGNORING_MATTE_COLOR_NO_SUPPORT, null, 19,
                        "full-alpha-m1"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.IGNORING_MATTE_COLOR_NO_SUPPORT, null, 26,
                        "full-alpha-m2"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.IGNORING_MATTE_COLOR_NO_SUPPORT, null, 33,
                        "full-alpha-m3"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.IGNORING_MATTE_COLOR_NO_PARTIAL_TRANSPARENCY,
                        null, 40, "bit-alpha"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.IGNORING_MATTE_COLOR_NO_SUPPORT, null, 47,
                        "many-colors"));
    }

    /**
     * Test matte color forced index.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testMatteColorForcedIndex() throws IOException {
        final File testDir = testDir("matte-color");
        buildSprites(filesystemSmartSpritesParameters(testDir, null, null, MessageLevel.INFO,
                SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX, PngDepth.INDEXED,
                SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));

        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-bit-alpha.png")).isIndexedColor()
                .hasBitAlpha();
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-full-alpha-m1.png")).isIndexedColor()
                .hasBitAlpha().isEqualTo(sprite(testDir, "img/sprite-full-alpha-m2.png"))
                .isNotEqualTo(sprite(testDir, "img/sprite-full-alpha-m3.png"));
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-full-alpha-m2.png")).isIndexedColor()
                .hasBitAlpha().isEqualTo(sprite(testDir, "img/sprite-full-alpha-m1.png"))
                .isNotEqualTo(sprite(testDir, "img/sprite-full-alpha-m3.png"));
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-full-alpha-m3.png")).isIndexedColor()
                .hasBitAlpha().isNotEqualTo(sprite(testDir, "img/sprite-full-alpha-m1.png"));
        org.carrot2.labs.test.Assertions.assertThat(sprite(testDir, "img/sprite-many-colors.png")).isIndexedColor()
                .doesNotHaveAlpha();

        assertThat(messages).isEquivalentTo(Message.MessageLevel.WARN,
                new Message(Message.MessageLevel.WARN, Message.MessageType.ALPHA_CHANNEL_LOSS_IN_INDEXED_COLOR, null,
                        19, "full-alpha-m1"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.ALPHA_CHANNEL_LOSS_IN_INDEXED_COLOR, null,
                        26, "full-alpha-m2"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.ALPHA_CHANNEL_LOSS_IN_INDEXED_COLOR, null,
                        33, "full-alpha-m3"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.IGNORING_MATTE_COLOR_NO_PARTIAL_TRANSPARENCY,
                        null, 40, "bit-alpha"),
                new Message(Message.MessageLevel.WARN, Message.MessageType.TOO_MANY_COLORS_FOR_INDEXED_COLOR, null, 47,
                        "many-colors", 293, 255));
    }

    /**
     * Test sprite image uid sha 512.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testSpriteImageUidSha512() throws IOException {
        final File testDir = testDir("sprite-image-uid-sha512");
        buildSprites(testDir);

        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(17 + 15, 17));
        assertThat(sprite(testDir, "img/sprite2.png")).hasSize(new Dimension(48, 47));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);

        // TODO: the generated digest depends on the content of the generated image, which
        // in turn depends on the Java version used.
        //
        // assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
    }

    /**
     * Test individual css file does not exist.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testIndividualCssFileDoesNotExist() throws IOException {
        final String path = testDir("does-not-exist").getPath();
        buildSprites(new ArrayList<>(Arrays.asList(path)));
        assertThat(messages).contains(Message.warn(MessageType.CSS_FILE_DOES_NOT_EXIST, path));
    }

    /**
     * Test directory provided as individual css file.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testDirectoryProvidedAsIndividualCssFile() throws IOException {
        final String path = testDir(".").getPath();
        buildSprites(new ArrayList<>(Arrays.asList(path)));
        assertThat(messages).contains(Message.warn(MessageType.CSS_PATH_IS_NOT_A_FILE, path));
    }

    /**
     * Test individual css files without output dir.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testIndividualCssFilesWithoutOutputDir() throws IOException {
        final File testDir = testDir("individual-css-files-without-output-dir");
        final File css = testDir.toPath().resolve("css/style-sprite.css").toFile();
        final File customCss = testDir.toPath().resolve("css/custom/style-sprite.css").toFile();
        final File otherCss = testDir.toPath().resolve("css-other/style-sprite.css").toFile();
        final File sprite = testDir.toPath().resolve("img/sprite.png").toFile();
        try {
            buildSprites(new ArrayList<>(Arrays.asList(testDir.toPath().resolve("css/style.css").toString(),
                    testDir.toPath().resolve("css/custom/style.css").toString(),
                    testDir.toPath().resolve("css-other/style.css").toString())));
            assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
            assertThat(css).hasSameTextualContentAs(testDir.toPath().resolve("css/style-expected.css").toFile());
            assertThat(customCss)
                    .hasSameTextualContentAs(testDir.toPath().resolve("css/custom/style-expected.css").toFile());
            assertThat(otherCss)
                    .hasSameTextualContentAs(testDir.toPath().resolve("css-other/style-expected.css").toFile());
            assertThat(sprite).exists();
            assertThat(sprite(testDir)).hasSize(new Dimension(17, 17));
        } finally {
            org.carrot2.util.FileUtils.deleteThrowingExceptions(css, otherCss, customCss, sprite);
        }
    }

    /**
     * Test individual css files with output dir.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testIndividualCssFilesWithOutputDir() throws IOException {
        final File testDir = testDir("individual-css-files-with-output-dir");
        final File outputDir = testDir.toPath().resolve("output").toFile();
        final File css = outputDir.toPath().resolve("style-sprite.css").toFile();
        final File customCss = outputDir.toPath().resolve("custom/style-sprite.css").toFile();
        final File otherCss = testDir.toPath().resolve("css-other/style-sprite.css").toFile();
        final File sprite = testDir.toPath().resolve("img/sprite.png").toFile();
        try {
            final String otherCssPath = testDir.toPath().resolve("css-other/style.css").toString();
            buildSprites(
                    new ArrayList<>(Arrays.asList(testDir.toPath().resolve("css/style.css").toString(),
                            testDir.toPath().resolve("css/custom/style.css").toString(), otherCssPath)),
                    testDir.toPath().resolve("css").toString(), outputDir.getPath());
            assertThat(css).hasSameTextualContentAs(testDir.toPath().resolve("css/style-expected.css").toFile());
            assertThat(customCss)
                    .hasSameTextualContentAs(testDir.toPath().resolve("css/custom/style-expected.css").toFile());
            assertThat(otherCss).doesNotExist();
            assertThat(sprite).exists();
            assertThat(sprite(testDir)).hasSize(new Dimension(17, 17));
            assertThat(messages)
                    .contains(Message.warn(MessageType.IGNORING_CSS_FILE_OUTSIDE_OF_ROOT_DIR, otherCssPath));
        } finally {
            FileUtils.deleteDirectory(outputDir);
            org.carrot2.util.FileUtils.deleteThrowingExceptions(sprite);
        }
    }

    /**
     * Test sprite margins.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testSpriteMargins() throws IOException {
        final File testDir = testDir("sprite-margins");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        final String horizontalSpritePath = "img/sprite-horizontal.png";
        assertThat(testDir.toPath().resolve(horizontalSpritePath)).exists();
        assertThat(sprite(testDir, horizontalSpritePath)).hasSize(new Dimension(48 + 100 + 100 + 48 + 48, 47 * 6));

        final String verticalSpritePath = "img/sprite-vertical.png";
        assertThat(sprite(testDir, verticalSpritePath)).hasSize(new Dimension(48 * 6, 47 + 100 + 100 + 47 + 47));

        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test sprite centering.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testSpriteCentering() throws IOException {
        final File testDir = testDir("sprite-centering");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        final String horizontalSpritePath = "img/sprite-horizontal.png";
        assertThat(testDir.toPath().resolve(horizontalSpritePath)).exists();
        assertThat(sprite(testDir, horizontalSpritePath)).hasSize(new Dimension(48, 47));

        final String verticalSpritePath = "img/sprite-vertical.png";
        assertThat(sprite(testDir, verticalSpritePath)).hasSize(new Dimension(48, 47));

        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
    }

    /**
     * Test case for bug SMARTSPRITES-69.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testCssSubfolders() throws IOException {
        final File testDir = testDir("css-in-subfolders");
        buildSprites(testDir);

        assertThat(processedCss()).hasSameTextualContentAs(expectedCss());
        assertThat(css("css/library/common-sprite.css"))
                .hasSameTextualContentAs(css("css/library/common-expected.css"));
        assertThat(testDir.toPath().resolve("img/sprite.png")).exists();
        assertThat(sprite(testDir)).hasSize(new Dimension(17, 17 + 16));
        assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);

        org.carrot2.util.FileUtils.deleteThrowingExceptions(css("css/library/common-sprite.css"));
    }

    /**
     * Test case for bug SMARTSPRITES-78. The bug was caused by the lack of clear contract on the format of paths in
     * {@link SpriteBuilder#buildSprites(java.util.Collection)}.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @Test
    void testCssFileApiInvocation() throws IOException {
        final File testDir = testDir("simple-horizontal-sprite");
        final File outputCss = testDir.toPath().resolve("css/style-sprite.css").toFile();
        final File sprite = testDir.toPath().resolve("img/sprite.png").toFile();

        try {
            buildSprites(new ArrayList<>(Arrays
                    .asList(testDir.toPath().resolve("css/style.css").toString().replace(File.separatorChar, '/'))));

            assertThat(outputCss).hasSameTextualContentAs(testDir.toPath().resolve("css/style-expected.css").toFile());
            assertThat(sprite).exists();
            assertThat(sprite(testDir)).hasSize(new Dimension(17 + 15 + 48, 47));
            assertThat(messages).doesNotHaveMessagesOfLevel(MessageLevel.WARN);
        } finally {
            org.carrot2.util.FileUtils.deleteThrowingExceptions(outputCss, sprite);
        }
    }

    /**
     * Clean up.
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    @AfterEach
    void cleanUp() throws IOException {
        if (spriteBuilder == null) {
            return;
        }

        // Delete sprite CSS
        final String rootDir = spriteBuilder.parameters.getRootDir();
        if (rootDir == null) {
            return;
        }

        org.carrot2.util.FileUtils.deleteThrowingExceptions(
                Path.of(rootDir, "css").toFile().listFiles((FilenameFilter) (dir, name) -> name.contains("-sprite")));

        // Delete sprites
        org.carrot2.util.FileUtils.deleteThrowingExceptions(
                Path.of(rootDir, "img").toFile().listFiles((FilenameFilter) (dir, name) -> name.startsWith("sprite")));
    }

    /**
     * Test dir.
     *
     * @param test
     *            the test
     *
     * @return the file
     */
    private File testDir(String test) {
        final String fixture = test.replace('\\', '/');
        final String fixtureRoot = fixture.contains("/") ? fixture.substring(0, fixture.indexOf('/')) : fixture;
        final Path destination = temporaryDirectory.resolve(fixtureRoot);
        final String fixtureResource = Path.of("fixtures", fixtureRoot).toString().replace('\\', '/');
        if (!java.nio.file.Files.exists(destination)
                && getClass().getClassLoader().getResource(fixtureResource) != null) {
            copyFixture(Path.of("fixtures", fixtureRoot), destination);
        }
        return destination.resolve(fixture.substring(fixtureRoot.length()).replaceFirst("^/", "")).toFile();
    }

    /**
     * Copy fixture.
     *
     * @param resourcePath
     *            the resource path
     * @param destination
     *            the destination
     */
    private void copyFixture(Path resourcePath, Path destination) {
        try {
            Path sourceRoot = Path
                    .of(getClass().getClassLoader().getResource(resourcePath.toString().replace('\\', '/')).toURI());
            try (var paths = java.nio.file.Files.walk(sourceRoot)) {
                paths.forEach(source -> {
                    Path relative = sourceRoot.relativize(source);
                    Path target = destination.resolve(relative);
                    try {
                        if (java.nio.file.Files.isDirectory(source)) {
                            java.nio.file.Files.createDirectories(target);
                        } else {
                            java.nio.file.Files.createDirectories(target.getParent());
                            java.nio.file.Files.copy(source, target);
                        }
                    } catch (IOException e) {
                        throw new IllegalStateException(e);
                    }
                });
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not copy fixture " + resourcePath, e);
        } catch (java.net.URISyntaxException e) {
            throw new IllegalStateException("Could not locate fixture " + resourcePath, e);
        }
    }

    /**
     * Sprite.
     *
     * @param testDir
     *            the test dir
     *
     * @return the buffered image
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    private BufferedImage sprite(final File testDir) throws IOException {
        return sprite(testDir, "img/sprite.png");
    }

    /**
     * Sprite.
     *
     * @param testDir
     *            the test dir
     * @param imagePath
     *            the image path
     *
     * @return the buffered image
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    private BufferedImage sprite(final File testDir, String imagePath) throws IOException {
        return ImageIO.read(testDir.toPath().resolve(imagePath).toFile());
    }

    /**
     * Expected css.
     *
     * @return the file
     */
    private File expectedCss() {
        return css("css/style-expected.css");
    }

    /**
     * Source css.
     *
     * @return the file
     */
    private File sourceCss() {
        return css("css/style.css");
    }

    /**
     * Processed css.
     *
     * @return the file
     */
    private File processedCss() {
        return processedCss(sourceCss());
    }

    /**
     * Css.
     *
     * @param cssPath
     *            the css path
     *
     * @return the file
     */
    private File css(String cssPath) {
        return Path.of(spriteBuilder.parameters.getRootDir(), cssPath).toFile();
    }

    /**
     * Processed css.
     *
     * @param sourceCss
     *            the source css
     *
     * @return the file
     */
    private File processedCss(File sourceCss) {
        return Path.of(spriteBuilder.getProcessedCssFile(sourceCss.getPath())).toFile();
    }

    /**
     * Builds the sprites.
     *
     * @param dir
     *            the dir
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    private void buildSprites(File dir) throws IOException {
        buildSprites(new SmartSpritesParameters(dir.getPath(), null, null, null,
                SmartSpritesParameters.DEFAULT_LOGGING_LEVEL, SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX,
                SmartSpritesParameters.DEFAULT_SPRITE_PNG_DEPTH, SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));
    }

    /**
     * Builds the sprites.
     *
     * @param cssFiles
     *            the css files
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    private void buildSprites(List<String> cssFiles) throws IOException {
        buildSprites(cssFiles, null, null);
    }

    /**
     * Builds the sprites.
     *
     * @param cssFiles
     *            the css files
     * @param rootDir
     *            the root dir
     * @param outputDir
     *            the output dir
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    private void buildSprites(List<String> cssFiles, String rootDir, String outputDir) throws IOException {
        buildSprites(new SmartSpritesParameters(rootDir, cssFiles, outputDir, null,
                SmartSpritesParameters.DEFAULT_LOGGING_LEVEL, SmartSpritesParameters.DEFAULT_CSS_FILE_SUFFIX,
                SmartSpritesParameters.DEFAULT_SPRITE_PNG_DEPTH, SmartSpritesParameters.DEFAULT_CSS_FILE_ENCODING));
    }

    /**
     * Builds the sprites.
     *
     * @param parameters
     *            the parameters
     *
     * @throws IOException
     *             Signals that an I/O exception has occurred.
     */
    private void buildSprites(SmartSpritesParameters parameters) throws IOException {
        spriteBuilder = new SpriteBuilder(parameters, messageLog);
        spriteBuilder.buildSprites();
    }

    /**
     * Filesystem smart sprites parameters.
     *
     * @param rootDir
     *            the root dir
     * @param outputDir
     *            the output dir
     * @param documentRootDir
     *            the document root dir
     * @param logLevel
     *            the log level
     * @param cssFileSuffix
     *            the css file suffix
     * @param spritePngDepth
     *            the sprite png depth
     * @param cssEncoding
     *            the css encoding
     *
     * @return the smart sprites parameters
     */
    private static SmartSpritesParameters filesystemSmartSpritesParameters(File rootDir, File outputDir,
            File documentRootDir, MessageLevel logLevel, String cssFileSuffix, PngDepth spritePngDepth,
            String cssEncoding) {
        return new SmartSpritesParameters(rootDir.getPath(), null, outputDir != null ? outputDir.getPath() : null,
                documentRootDir != null ? documentRootDir.getPath() : null, logLevel, cssFileSuffix, spritePngDepth,
                cssEncoding);
    }

}
