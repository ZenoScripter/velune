@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.velune.app.ui.shapes

import androidx.compose.material3.MaterialShapes as M

/**
 * Velune uses plain shapes only. Lobed, scalloped and gear-like polygons are
 * mapped to a circle, so every call site keeps the same type and compiles.
 */
object MaterialShapes {
    val Cookie4Sided = M.Circle
    val Cookie6Sided = M.Circle
    val Cookie7Sided = M.Circle
    val Cookie9Sided = M.Circle
    val Cookie12Sided = M.Circle
    val Clover4Leaf = M.Circle
    val Clover8Leaf = M.Circle
    val SoftBurst = M.Circle
    val Sunny = M.Circle
    val Puffy = M.Circle
    val Flower = M.Circle
    val Arch = M.Arch
    val Circle = M.Circle
    val Gem = M.Gem
    val Heart = M.Heart
    val Pentagon = M.Pentagon
    val Pill = M.Pill
    val Slanted = M.Slanted
    val Square = M.Square
}
