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

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.*;
import hu.blackbelt.judo.meta.psm.support.PsmModelResourceSupport;
import hu.blackbelt.judo.meta.psm.type.*;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.report.jasper.JavaNamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaReportHelper.*;
import static hu.blackbelt.judo.psm.generator.report.jasper.ObjectTypeHelper.*;

@TemplateHelper
public class ModelHelper extends StaticMethodValueResolver {
    public static final Logger log = LoggerFactory.getLogger(StaticMethodValueResolver.class);

    public synchronized static PsmModelResourceSupport modelWrapper(Model model) {
        PsmModelResourceSupport modelWrapper = PsmModelResourceSupport.psmModelResourceSupportBuilder()
                .resourceSet(model.eResource().getResourceSet()).uri(model.eResource().getURI())
                .build();
        return modelWrapper;
    }

    @SuppressWarnings("unchecked")
    public static <T extends EObject> T getSpecifiedContainer(EObject object, Class<T> clazz) {
        EObject root = object;
        while (root.eContainer() != null) {
            if (clazz.isAssignableFrom(root.getClass())) {
                return (T) root;
            }
            root = root.eContainer();
        }
        if (clazz.isAssignableFrom(root.getClass())) {
            return (T) root;
        }
        return null;
    }

    public static String modelReportPackageName(Model namedElement) {
        return reportPackageName() + safeNamedElementOriginalNameWithSeparator(namedElement, ".");
    }

    public static String modelReportParentPath(Model namedElement) {
        return reportPackageName().replaceAll("\\.", "/" ) +
                '/' + safeNamedElementOriginalNameWithSeparator(namedElement, "/");
    }

    public static boolean isMatchWithFilter(TransferObjectType transferObjectType) {
        if (transferObjectType == null) {
            throw new IllegalArgumentException("Transfer object is not defined!");
        }
        Optional<Pattern> pattern = Optional.empty();
        if (reportFqNameFilter() != null && !"".equals(reportFqNameFilter())) {
            pattern = Optional.of(Pattern.compile(reportFqNameFilter()));
        }
        Optional<Pattern> finalPattern = pattern;
        String toTest = fqName(transferObjectType.getNamespace(),
                "::", false) + "::" + transferObjectType.getName();
        boolean match = finalPattern.isEmpty() || finalPattern.get()
                .matcher(toTest).find();

        log.debug("Test match: " + toTest  + " Match: " + match + " Regex: " +
                Optional.ofNullable(reportFqNameFilter()).orElse(""));

        return match;
    }

    public static List<TransferObjectType> allReportTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(o -> !o.isOptional())
                .filter(o -> !o.isAccessPoint())
                .filter(o -> !o.isQueryCustomizer())
                .filter(o -> !isParameterTransferObject(o))
                .filter(o -> !isMetadataType(o))
                .filter(o -> !isActorType(o))
                .filter(o -> !isEntity(o))
                .filter(o -> !isGetRangeInputType(o))
                .collect(Collectors.toList());
    }

}
