package com.jasper.basic.oop.inheritence.sealedClass;

/**
 * @author jasper
 * @since 2026-12-22 15:52:02 <br>
 *     final 不允许继续被继承 sealed 继续限制下一层子类 non-sealed 解除密封，允许任意类继承
 */
public sealed class Shape permits Circle, Rectangle {}
