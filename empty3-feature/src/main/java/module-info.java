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
 */

module empty3.feature {
    requires transitive empty3.core;
    requires java.datatransfer;
    requires transitive java.desktop;
    requires java.logging;
    requires org.apache.commons.net;
    requires org.slf4j;

    exports one.empty3;
    exports one.empty3.csv;
    exports one.empty3.exp;
    exports one.empty3.feature;
    exports one.empty3.feature.model;
    exports one.empty3.feature.model.histograms;
    exports one.empty3.feature.model.kmeans;
    exports one.empty3.feature.model.motion;
    exports one.empty3.feature.model.opsNto1;
    exports one.empty3.feature.model.pio;
    exports one.empty3.feature.model.selection;
    exports one.empty3.feature.model.shape;
    exports one.empty3.feature.model.snakes;
    exports one.empty3.feature.model.stack;
    exports one.empty3.feature.process;
    exports one.empty3.growth;
    exports one.empty3.growth.actionstype;
    exports one.empty3.growth.graphics;
    exports one.empty3.io;
    exports one.empty3.neuralnetwork;
    exports one.empty3.neuralnetwork.of;
    exports one.empty3.neuralnetwork.trainfacedetectdev;
}
