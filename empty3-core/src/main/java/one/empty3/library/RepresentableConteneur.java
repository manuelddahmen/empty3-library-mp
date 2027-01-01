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
 *
 *
 */

/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package one.empty3.library;


import java.util.*;

/*__
 * @author Atelier
 */
public class RepresentableConteneur extends Representable implements IMovable, IScalable {

    private StructureMatrix<Representable> re = new StructureMatrix(1, Representable.class);

    public RepresentableConteneur() {
    }


    public synchronized void add(Representable r) {
        re.add(1, r);
    }

    public synchronized void clear() {
        re.getData1d().clear();
    }


    public Iterator<Representable> iterator() {
        return re.getData1d().iterator();
    }

    public synchronized void remove(Representable r2) {
        re.getData1d().remove(r2);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("conteneur (\n\n");

        Iterator<Representable> rs = iterator();

        while (rs.hasNext()) {
            Representable next = rs.next();

            sb.append(next.toString());
        }

        sb.append("\n\n)\n\n");

        return sb.toString();
    }

    @Override
    public void moveAdd(Point3D add) {
        Iterator<Representable> rs = iterator();

        while (rs.hasNext()) {
            Representable next = rs.next();

            if (next instanceof IMovable) {
                ((IMovable) next).moveAdd(add);
            }
        }

    }

    @Override
    public void moveTo(Point3D to) {

        Iterator<Representable> rs = iterator();

        while (rs.hasNext()) {
            Representable next = rs.next();
            if (next instanceof IMovable) {
                ((IMovable) next).moveTo(to);
            }

        }
    }

    @Override
    public void scale(Point3D center, double scale) {

        Iterator<Representable> rs = iterator();

        while (rs.hasNext()) {
            Representable next = rs.next();

            if (next instanceof IScalable) {
                ((IScalable) next).scale(center, scale);
            }
        }
    }

    @Override
    public void scale(double scale) {

        Iterator<Representable> rs = iterator();

        while (rs.hasNext()) {
            Representable next = rs.next();

            if (next instanceof IScalable) {
                ((IScalable) next).scale(scale);
            }
        }
    }

    @Override
    public StructureMatrix getDeclaredProperty(String name) {
        if ("listRepresentable".equals(name)) {
            return super.getDeclaredProperty("re");
        }
        return super.getDeclaredProperty(name);
    }

    @Override
    public void declareProperties() {
        super.declareProperties();
        getDeclaredDataStructure().put("re/representables list", re);
    }

    public List<Representable> getListRepresentable() {
        return re.getData1d();
    }

    public StructureMatrix<Representable> getRe() {
        return re;
    }

    public void setRe(StructureMatrix<Representable> re) {
        this.re = re;
    }

    @Override
    public void texture(ITexture tc) {
        for (int i = 0; i < getListRepresentable().size(); i++) {
            getListRepresentable().get(i).texture(tc);
        }
    }

    @Override
    public void setOrig(Point3D orig) {
        getListRepresentable().forEach(r -> r.setOrig(r.getOrig().plus(orig)));
    }
}
