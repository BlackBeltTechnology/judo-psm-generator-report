package hu.blackbelt.judo.psm.generator.report.jasper;

/*-
 * #%L
 * JUDO PSM Generator Report
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.namespace.Annotation;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.*;
import org.eclipse.emf.common.util.EList;

import static hu.blackbelt.judo.psm.generator.report.jasper.JavaApiHelper.className;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaApiHelper.namedElementApiPackageName;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaNamespaceHelper.fqName;

@TemplateHelper
public class AttributeHelper extends StaticMethodValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof TransferAttribute) {
            TransferAttribute transferAttribute = (TransferAttribute) context;
            if ("container".equals(name)) {
                return transferAttribute.eContainer();
            } else if ("hasParam".equals(name)) {
                return isParametrizedAttribute(transferAttribute);
            }
        }
        return super.resolve(context, name);
    }

    public static boolean isParametrizedAttribute(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && ((PrimitiveAccessor) transferAttribute.getBinding()).getGetterExpression().getParameterType() != null;
    }

    public static boolean isQueryOrDefaultValueAttribute(TransferAttribute transferAttribute) {
        return isParametrizedAttribute(transferAttribute)
                || hasQueryWithoutParamAnnotation(transferAttribute)
                || hasDefaultValueAnnotation(transferAttribute);
    }


    public static boolean hasQueryWithoutParamAnnotation(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && hasAnnotation(transferAttribute.getBinding().getAnnotations(), "QueryWithoutParameter");
    }

    public static boolean hasDefaultValueAnnotation(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && hasAnnotation(transferAttribute.getBinding().getAnnotations(), "DefaultValue")
                || hasAnnotation(transferAttribute.getAnnotations(), "TransferObjectAttributeWithDefaultValue");
    }

    public static boolean isDerivedAttribute(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor);
    }

    public static boolean isStaticData(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof StaticData);
    }

    public static boolean isOptionalAttribute(TransferAttribute transferAttribute) {
        return StoredVariableHelper.isGenerateOptionalTypes() && !transferAttribute.isRequired();
    }

    public static boolean hasAnnotation(EList<Annotation> annotations, String name){
        return annotations.stream().anyMatch(ann -> name.equals(ann.getName()));
    }


}
