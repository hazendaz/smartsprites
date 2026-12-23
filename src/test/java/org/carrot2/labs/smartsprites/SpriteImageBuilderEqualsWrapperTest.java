/*
 * SPDX-License-Identifier: BSD-3-Clause
 * See LICENSE file for details.
 *
 * Copyright 2021-2026 Hazendaz
 * Copyright (C) 2007-2009, Stanisław Osiński.
 */
package org.carrot2.labs.smartsprites;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

/** Tests content-based image equality used when de-duplicating sprite images. */
class SpriteImageBuilderEqualsWrapperTest {

    /**
     * Instantiates a new sprite image builder equals wrapper test.
     */
    SpriteImageBuilderEqualsWrapperTest() {
    }

    /**
     * Null image has zero hash and does not equal other types.
     */
    @Test
    void nullImageHasZeroHashAndDoesNotEqualOtherTypes() {
        final SpriteImageBuilder.BufferedImageEqualsWrapper wrapper = new SpriteImageBuilder.BufferedImageEqualsWrapper(
                null);

        assertThat(wrapper.hashCode()).isZero();
        assertThat(wrapper).isNotEqualTo(null);
        assertThat(wrapper).isNotEqualTo("image");
    }

    /**
     * Wrapper is equal to itself.
     */
    @Test
    void wrapperIsEqualToItself() {
        final SpriteImageBuilder.BufferedImageEqualsWrapper wrapper = new SpriteImageBuilder.BufferedImageEqualsWrapper(
                new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));

        assertThat(wrapper).isEqualTo(wrapper);
    }

    /**
     * Equal images match and ignore fully transparent pixel colors.
     */
    @Test
    void equalImagesMatchAndIgnoreFullyTransparentPixelColors() {
        final BufferedImage first = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        final BufferedImage second = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        first.setRGB(0, 0, 0x00112233);
        second.setRGB(0, 0, 0x00abcdef);
        first.setRGB(1, 1, 0xff123456);
        second.setRGB(1, 1, 0xff123456);

        final SpriteImageBuilder.BufferedImageEqualsWrapper firstWrapper = new SpriteImageBuilder.BufferedImageEqualsWrapper(
                first);
        final SpriteImageBuilder.BufferedImageEqualsWrapper secondWrapper = new SpriteImageBuilder.BufferedImageEqualsWrapper(
                second);

        assertThat(firstWrapper).isEqualTo(secondWrapper);
        assertThat(firstWrapper.hashCode()).isEqualTo(secondWrapper.hashCode());
    }

    /**
     * Images differ when visible pixels or image dimensions differ.
     */
    @Test
    void imagesDifferWhenVisiblePixelsOrImageDimensionsDiffer() {
        final BufferedImage first = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        final BufferedImage differentPixel = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        differentPixel.setRGB(0, 0, 0xff000001);
        final BufferedImage differentSize = new BufferedImage(1, 2, BufferedImage.TYPE_INT_ARGB);

        final SpriteImageBuilder.BufferedImageEqualsWrapper wrapper = new SpriteImageBuilder.BufferedImageEqualsWrapper(
                first);

        assertThat(wrapper).isNotEqualTo(new SpriteImageBuilder.BufferedImageEqualsWrapper(differentPixel));
        assertThat(wrapper).isNotEqualTo(new SpriteImageBuilder.BufferedImageEqualsWrapper(differentSize));
    }

    /**
     * Images differ when buffered image types differ.
     */
    @Test
    void imagesDifferWhenBufferedImageTypesDiffer() {
        final BufferedImage argb = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        final BufferedImage rgb = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);

        assertThat(new SpriteImageBuilder.BufferedImageEqualsWrapper(argb))
                .isNotEqualTo(new SpriteImageBuilder.BufferedImageEqualsWrapper(rgb));
    }

    /**
     * Large images use multi point hash sampling.
     */
    @Test
    void largeImagesUseMultiPointHashSampling() {
        final BufferedImage first = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        final BufferedImage equal = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        first.setRGB(4, 4, 0xffaabbcc);
        equal.setRGB(4, 4, 0xffaabbcc);
        final BufferedImage different = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        different.setRGB(4, 4, 0xff112233);

        final SpriteImageBuilder.BufferedImageEqualsWrapper firstWrapper = new SpriteImageBuilder.BufferedImageEqualsWrapper(
                first);
        assertThat(firstWrapper.hashCode())
                .isEqualTo(new SpriteImageBuilder.BufferedImageEqualsWrapper(equal).hashCode());
        assertThat(firstWrapper.hashCode())
                .isNotEqualTo(new SpriteImageBuilder.BufferedImageEqualsWrapper(different).hashCode());
    }
}
