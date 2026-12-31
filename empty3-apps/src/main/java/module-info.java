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

module empty3.apps {
    requires transitive empty3.core;
    requires transitive empty3.feature;
    requires com.google.api.client;
    requires com.google.api.client.json.gson;
    requires com.google.api.services.vision;
    requires com.google.auth.oauth2;
    requires com.google.common;
    requires com.google.gson;
    requires google.api.client;
    requires java.datatransfer;
    requires java.desktop;
    requires java.logging;
    requires org.checkerframework.checker.qual;
    requires org.slf4j;
    requires kotlin.stdlib;

    exports one.empty3.apps.facedetect.jvm;
    exports one.empty3.apps.testobject;
    exports one.empty3.tests;
    exports one.empty3.testagentcode;
    exports one.empty3.library.tests;

    opens one.empty3.testagentcode;
}
