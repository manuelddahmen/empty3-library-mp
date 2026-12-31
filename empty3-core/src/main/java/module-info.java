/*
 *
 *  *
 *  *  * Copyright (c) 2025. Manuel Daniel Dahmen
 *  *  *
 *  *  *
 *  *  *    Copyright 2024 Manuel Daniel Dahmen
 *  *  *
 *  *  *    Licensed under the Apache License, Version 2.0 (the "License");
 *  *  *    you may not use this file except in compliance with the License.
 *  *  *    You may obtain a copy of the License at
 *  *  *
 *  *  *        http://www.apache.org/licenses/LICENSE-2.0
 *  *  *
 *  *  *    Unless required by applicable law or agreed to in writing, software
 *  *  *    distributed under the License is distributed on an "AS IS" BASIS,
 *  *  *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  *  *    See the License for the specific language governing permissions and
 *  *  *    limitations under the License.
 *  *
 *  *
 *
 *
 *
 *  * Created by Manuel D Dahmen 2026
 *  *
 *
 */

module empty3.core {
    requires java.datatransfer;
    requires transitive java.desktop;
    requires java.logging;
    requires transitive partial.desktop;
    requires org.slf4j;
    requires kotlin.stdlib;

    exports one.empty3.library;
    exports one.empty3.library.core.nurbs;
    exports one.empty3.library.core.lighting;
    exports one.empty3.library.core.export;
    exports one.empty3.library.core.bsp;
    exports one.empty3.library.core.aonb;
    exports one.empty3.library.core.animation;
    exports one.empty3.library.core.extra;
    exports one.empty3.library.core.gdximports;
    exports one.empty3.library.core.integration;
    exports one.empty3.library.core.iterate;
    exports one.empty3.library.core.math;
    exports one.empty3.library.core.mesh;
    exports one.empty3.library.core.physics;
    exports one.empty3.library.core.tribase;
    exports one.empty3.library.core.move;
    exports one.empty3.library.core.script;
    exports one.empty3.library.core.units;
    exports one.empty3.library.core.Engine;
    exports one.empty3.library.objloader;
    exports one.empty3.library.exporters.obj;
    exports one.empty3.library.colorcomp;
    exports one.empty3.library.lang;
    exports one.empty3.library.modelerview;
    exports one.empty3.library.svgtexture;
    exports one.empty3.library.optimize;
    exports one.empty3.library.stl_loader;
    exports one.empty3.library.utils;
    exports one.empty3.library.core.builder;
    exports one.empty3.library1.shader.language.cpp;
    exports one.empty3.library1.shader;
    exports one.empty3.library1.tree.functions;
    exports one.empty3.library1.tree;
    exports one.empty3.library1.tree.editor;
    exports one.empty3.pointset;
    exports one.empty3.scenario;
    exports one.empty3.gui;
    exports one.empty3.buildutil;
    exports one.empty3.samples;

    opens one.empty3.library1.tree;
    opens one.empty3.library1.tree.functions;
    opens one.empty3.library;
    opens one.empty3.library1.shader;
    opens one.empty3.library.core.math;
}
