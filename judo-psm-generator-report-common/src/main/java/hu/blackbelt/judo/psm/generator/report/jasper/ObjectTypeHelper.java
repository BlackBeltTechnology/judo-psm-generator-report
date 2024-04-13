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

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType;
import hu.blackbelt.judo.meta.psm.data.EntityType;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.*;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.report.jasper.AttributeHelper.*;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaReportHelper.namedElementReportPackageName;
import static hu.blackbelt.judo.psm.generator.report.jasper.ModelHelper.*;
import static hu.blackbelt.judo.psm.generator.report.jasper.RelationHelper.*;

@TemplateHelper
public class ObjectTypeHelper extends StaticMethodValueResolver {

    @Override
    public Object resolve(final Object context) {
        return UNRESOLVED;
    }

    @Override
    public Set<Map.Entry<String, Object>> propertySet(Object context) {
        return new HashSet<>();
    }

    public static boolean isActorType(TransferObjectType transferObjectType) {
        return transferObjectType.getActorType() != null;
    }

    public static boolean isOptional(TransferObjectType transferObjectType) {
        return transferObjectType.isOptional();
    }

    public static boolean isQueryCustomizer(TransferObjectType transferObjectType) {
        return transferObjectType.isQueryCustomizer();
    }


    private static CacheLoader<TransferObjectType, Boolean> isMetadataTypeCacheLoader = new CacheLoader<>() {
        @Override
        public Boolean load(TransferObjectType key) {
            return isMetadataTypeForCache(key);
        }
    };

    private static LoadingCache<TransferObjectType, Boolean> isMetadataTypeLoadingCache =
            CacheBuilder.newBuilder()
                    .build(isMetadataTypeCacheLoader);

    public static boolean isMetadataType(TransferObjectType transferObjectType) {
        try {
            return isMetadataTypeLoadingCache.get(transferObjectType);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean isMetadataTypeForCache(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceTransferOperation()
                .anyMatch(o ->
                        o.getBehaviour() != null
                                && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.GET_METADATA
                                && o.getOutput() != null
                                && (o.getOutput().getType().equals(transferObjectType)
                                || o.getOutput().getType().getRelations().stream().anyMatch(r -> r.getTarget().equals(transferObjectType)))
                );
    }

    private static CacheLoader<TransferObjectType, Boolean> isGetRangeInputTypeCacheLoader = new CacheLoader<>() {
        @Override
        public Boolean load(TransferObjectType key) {
            return isGetRangeInputTypeForCache(key);
        }
    };

    private static LoadingCache<TransferObjectType, Boolean> iisGetRangeInputTypeLoadingCache =
            CacheBuilder.newBuilder()
                    .build(isGetRangeInputTypeCacheLoader);

    public static boolean isGetRangeInputType(TransferObjectType transferObjectType) {
        try {
            return iisGetRangeInputTypeLoadingCache.get(transferObjectType);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean isGetRangeInputTypeForCache(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceTransferOperation()
                .anyMatch(o ->
                        o.getBehaviour() != null
                                && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.GET_RANGE
                                && o.getInput() != null
                                && o.getInput().getType().equals(transferObjectType)
                );
    }

    private static CacheLoader<TransferObjectType, EntityType> getEntityCacheLoader = new CacheLoader<>() {
        @Override
        public EntityType load(TransferObjectType key) {
            return getEntityForCache(key);
        }
    };

    private static LoadingCache<TransferObjectType, EntityType> getEntityLoadingCache =
            CacheBuilder.newBuilder()
                    .build(getEntityCacheLoader);

    public static EntityType getEntity(TransferObjectType transferObjectType) {
        try {
            return getEntityLoadingCache.get(transferObjectType);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
    private static EntityType getEntityForCache(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model).getStreamOfPsmDataEntityType()
                .filter(e -> e.getDefaultRepresentation() == transferObjectType).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Entity representation not found: " + transferObjectType.getName()));
    }

    private static CacheLoader<TransferObjectType, Boolean> isEntityCacheLoader = new CacheLoader<>() {
        @Override
        public Boolean load(TransferObjectType key) {
            return isEntityForCache(key);
        }
    };

    private static LoadingCache<TransferObjectType, Boolean> isEntityLoadingCache =
            CacheBuilder.newBuilder()
                    .build(isEntityCacheLoader);

    public static boolean isEntity(TransferObjectType transferObjectType) {
        try {
            return isEntityLoadingCache.get(transferObjectType);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean isEntityForCache(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model).getStreamOfPsmDataEntityType()
                .filter(e -> e.getDefaultRepresentation() == transferObjectType).findFirst().isPresent();
    }


    public static boolean isMapped(TransferObjectType transferObjectType) {
        return (transferObjectType instanceof MappedTransferObjectType);
    }


    public static boolean isParameterTransferObject(TransferObjectType transferObjectType) {
        return transferObjectType.getAnnotations().stream().filter(a -> a.getName().equals("ParameterObject")).findAny().isPresent();
    }

    public static List<TransferAttribute> allReportAttributes(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream()
                .filter(a -> !isParametrizedAttribute(a))
                .filter(a -> !isQueryOrDefaultValueAttribute(a))
                .filter(a -> !a.getName().startsWith("_"))
                .collect(Collectors.toList());
    }

    public static List<TransferAttribute> allModifiableAttributes(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream()
                .filter(a -> !isParametrizedAttribute(a))
                .filter(a -> !isQueryOrDefaultValueAttribute(a))
                .filter(a -> !isDerivedAttribute(a))
                .filter(a -> !a.getName().startsWith("_"))
                .collect(Collectors.toList());
    }

    public static List<TransferOperation> allOperations(TransferObjectType transferObjectType) {
        return transferObjectType.getOperations().stream()
                .filter(o -> o.getBehaviour() == null)
                .collect(Collectors.toList());
    }

    public static List<TransferAttribute> allParametrizedAttributes(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream()
                .filter(a -> isParametrizedAttribute(a))
                .collect(Collectors.toList());
    }

    public static List<TransferAttribute> allAttributes(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream().filter(a -> !isParametrizedAttribute(a)).collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allModifiableEmbeddedMappedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> r.isEmbedded()
                        && !isDerivedRelation(r)
                        && !isParameterizedRelation(r)
                        && isMapped(r.getTarget()))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allEmbeddedMappedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> r.isEmbedded()
                        && !isParameterizedRelation(r)
                        && isMapped(r.getTarget()))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allEmbeddedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> r.isEmbedded()
                        && !isParameterizedRelation(r)
                        && !isEntity(r.getTarget()))
                .collect(Collectors.toList());
    }

}
