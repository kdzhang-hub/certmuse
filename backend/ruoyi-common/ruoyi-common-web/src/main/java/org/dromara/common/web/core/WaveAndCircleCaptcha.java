package org.dromara.common.web.core;

import cn.hutool.captcha.AbstractCaptcha;
import cn.hutool.captcha.generator.CodeGenerator;
import cn.hutool.captcha.generator.RandomGenerator;
import cn.hutool.core.img.GraphicsUtil;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.RandomUtil;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.Serial;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 带干扰线、波浪和圆形干扰元素的验证码实现，用于增强验证码识别难度。
 *
 * @author Lion Li
 */
public class WaveAndCircleCaptcha extends AbstractCaptcha {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 构造默认长度为 4 的验证码。
     *
     * @param width  图片宽度
     * @param height 图片高度
     */
    public WaveAndCircleCaptcha(int width, int height) {
        this(width, height, 4);
    }

    /**
     * 构造指定验证码长度的验证码对象。
     *
     * @param width     图片宽度
     * @param height    图片高度
     * @param codeCount 验证码字符数
     */
    public WaveAndCircleCaptcha(int width, int height, int codeCount) {
        this(width, height, codeCount, 6);
    }

    /**
     * 构造指定字符数与干扰数的验证码对象。
     *
     * @param width          图片宽度
     * @param height         图片高度
     * @param codeCount      验证码字符数
     * @param interfereCount 干扰元素数量
     */
    public WaveAndCircleCaptcha(int width, int height, int codeCount, int interfereCount) {
        this(width, height, new RandomGenerator(codeCount), interfereCount);
    }

    /**
     * 使用指定验证码生成器构造验证码对象。
     *
     * @param width          图片宽度
     * @param height         图片高度
     * @param generator      验证码生成器
     * @param interfereCount 干扰元素数量
     */
    public WaveAndCircleCaptcha(int width, int height, CodeGenerator generator, int interfereCount) {
        super(width, height, generator, interfereCount);
    }

    /**
     * 构造带字体缩放比例的验证码对象。
     *
     * @param width          图片宽度
     * @param height         图片高度
     * @param codeCount      验证码字符数
     * @param interfereCount 干扰元素数量
     * @param size           字体相对尺寸
     */
    public WaveAndCircleCaptcha(int width, int height, int codeCount, int interfereCount, float size) {
        super(width, height, new RandomGenerator(codeCount), interfereCount, size);
    }

    /**
     * 生成验证码图片并绘制文字、扭曲效果及干扰图形。
     *
     * @param code 验证码文本
     * @return 生成后的验证码图片
     */
    @Override
    public Image createImage(String code) {
        final BufferedImage image = new BufferedImage(
            width,
            height,
            (null == this.background) ? BufferedImage.TYPE_4BYTE_ABGR : BufferedImage.TYPE_INT_RGB
        );
        final Graphics2D g = ImgUtil.createGraphics(image, this.background);

        try {
            drawString(g, code);
            // 扭曲
            shear(image);
            drawInterfere(g);
        } finally {
            g.dispose();
        }

        return image;
    }

    /**
     * 绘制验证码文本并开启文字抗锯齿。
     *
     * @param g    图形上下文
     * @param code 验证码文本
     */
    private void drawString(Graphics2D g, String code) {
        // 设置抗锯齿（让字体渲染更清晰）
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (this.textAlpha != null) {
            g.setComposite(this.textAlpha);
        }

        GraphicsUtil.drawStringColourful(g, code, this.font, this.width, this.height);
    }

    /**
     * 绘制圆形与波浪线干扰元素。
     *
     * @param g 图形上下文
     */
    protected void drawInterfere(Graphics2D g) {
        ThreadLocalRandom random = RandomUtil.getRandom();
        int circleCount = Math.max(0, this.interfereCount - 1);

        // 圈圈
        for (int i = 0; i < circleCount; i++) {
            g.setColor(ImgUtil.randomColor(random));
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            int w = random.nextInt(height >> 1);
            int h = random.nextInt(height >> 1);
            g.drawOval(x, y, w, h);
        }

        // 仅 1 条平滑波浪线
        if (this.interfereCount >= 1) {
            g.setColor(getRandomColor(120, 230, random));
            drawSmoothWave(g, random);
        }
    }

    /**
     * 绘制平滑波浪线干扰轨迹。
     *
     * @param g      图形上下文
     * @param random 随机数生成器
     */
    private void drawSmoothWave(Graphics2D g, ThreadLocalRandom random) {
        int amplitude = random.nextInt(8) + 5;        // 波动幅度
        int wavelength = random.nextInt(40) + 30;     // 波长
        double phase = random.nextDouble() * Math.PI * 2;

        // ✅ 关键：限制 baseY 在中间区域
        int centerY = height / 2;
        int verticalJitter = Math.max(5, height / 6); // 至少偏移5像素
        int baseY = centerY - verticalJitter + random.nextInt(verticalJitter * 2);

        g.setStroke(new BasicStroke(2.5f)); // 线宽

        int[] xPoints = new int[width];
        int[] yPoints = new int[width];
        for (int x = 0; x < width; x++) {
            int y = baseY + (int) (amplitude * Math.sin((double) x / wavelength * 2 * Math.PI + phase));
            // 限制 y 不要超出图像边界（可选）
            y = Math.max(amplitude, Math.min(y, height - amplitude));
            xPoints[x] = x;
            yPoints[x] = y;
        }
        g.drawPolyline(xPoints, yPoints, width);
    }

    /**
     * 生成指定 RGB 范围内的随机颜色。
     *
     * @param min    最小颜色值
     * @param max    最大颜色值
     * @param random 随机数生成器
     * @return 随机颜色
     */
    private Color getRandomColor(int min, int max, ThreadLocalRandom random) {
        int range = max - min;
        return new Color(
            min + random.nextInt(range),
            min + random.nextInt(range),
            min + random.nextInt(range)
        );
    }

    /**
     * 从原图反向取样，避免在同一画布上调用原生 copyArea 时发生重叠拷贝。
     * 波幅随画布大小限制，避免字符被移出边界。
     */
    private void shear(BufferedImage image) {
        ThreadLocalRandom random = RandomUtil.getRandom();
        double phaseX = random.nextDouble(2 * Math.PI);
        double phaseY = random.nextDouble(2 * Math.PI);
        int[] offsetX = new int[height];
        int[] offsetY = new int[width];
        for (int y = 0; y < height; y++) {
            offsetX[y] = (int) Math.round(width * 0.025 * Math.sin(2 * Math.PI * y / height + phaseX));
        }
        for (int x = 0; x < width; x++) {
            offsetY[x] = (int) Math.round(height * 0.05 * Math.sin(4 * Math.PI * x / width + phaseY));
        }

        int[] source = image.getRGB(0, 0, width, height, null, 0, width);
        int[] row = new int[width];
        int fill = background == null ? 0 : background.getRGB();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int sx = x - offsetX[y];
                int sy = y - offsetY[x];
                row[x] = sx >= 0 && sx < width && sy >= 0 && sy < height ? source[sy * width + sx] : fill;
            }
            image.setRGB(0, y, width, 1, row, 0, width);
        }
    }
}
