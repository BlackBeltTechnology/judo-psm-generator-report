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
import hu.blackbelt.judo.dispatcher.api.FileType;
import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.measure.MeasuredType;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.report.jasper.AttributeHelper.isOptionalAttribute;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaNamespaceHelper.*;

@TemplateHelper
public class JavaReportHelper extends StaticMethodValueResolver {

    public static String namespaceElementApiFqPath(NamespaceElement namespaceElement) {
        return ((StoredVariableHelper.getApiPrefixLocal().equals("")
                ? ""
                : StoredVariableHelper.getApiPrefixLocal() + ".")).replaceAll(".", "/")
                + fqName(namespaceElement.getNamespace(), "/", true);
    }

    public static String apiPackageName() {
        return (StoredVariableHelper.getApiPrefixLocal().equals("")
                ? ""
                : StoredVariableHelper.getApiPrefixLocal() + ".");
    }

    public static String namespaceElementReportFqPath(NamespaceElement namespaceElement) {
        return ((StoredVariableHelper.getReportPrefixLocal().equals("")
                    ? ""
                    : StoredVariableHelper.getReportPrefixLocal() + ".")).replaceAll(".", "/")
                + fqName(namespaceElement.getNamespace(), "/", true);
    }

    public static String reportPackageName() {
        return (StoredVariableHelper.getReportPrefixLocal().equals("")
                ? ""
                : StoredVariableHelper.getReportPrefixLocal() + ".");
    }

    public static String namedElementReportPackageName(NamedElement namedElement) {
        return reportPackageName() + namedElementPackageName(namedElement);
    }

    public static String namedElementReportFqName(NamedElement namedElement) {
        return reportPackageName() + namedElementPackageName(namedElement) +
                "." + safeNamedElementOriginalNameForClassNames(namedElement);
    }

    public static String namedElementReportParentPath(NamedElement namedElement) {
        return reportPackageName().replaceAll("\\.", "/" ) + namedElementParentPath(namedElement);
    }

    public static String dtoName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()));
    }

    public static String dtoFqName(TransferObjectType transferObjectType) {
        return namedElementApiPackageName(transferObjectType) + "." + dtoName(transferObjectType);
    }

    /*
    public static List<TransferObjectType> allDaoTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isDao)
                .collect(Collectors.toList());
    }

    public static String daoName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName() + "Dao"));
    }

    public static String staticQueryNavigationName(StaticNavigation staticNavigation) {
        return StringUtils.capitalize(safeName(staticNavigation.getName() + "Dao"));
    }

    public static String staticQueryDataName(StaticData staticData) {
        return StringUtils.capitalize(safeName(staticData.getName() + "Dao"));
    }

    public static String daoFqName(TransferObjectType transferObjectType) {
        return namedElementApiPackageName(transferObjectType) + "." + daoName(transferObjectType);
    }

    public static String staticQueryNavigationFqName(StaticNavigation staticNavigation) {
        return staticQueryNavigationPackageName(staticNavigation) + "." + StringUtils.capitalize(safeName(staticNavigation.getName()) + "Dao");
    }

    public static String staticQueryDataFqName(StaticData staticData) {
        return staticQueryDataPackageName(staticData) + "." + StringUtils.capitalize(safeName(staticData.getName() + "Dao"));
    }

    public static String relationQueryCustomizerName(TransferObjectRelation transferObjectRelation) {
        return StringUtils.capitalize(((TransferObjectType) transferObjectRelation.eContainer()).getName())
                + "Relation" + StringUtils.capitalize(safeName(transferObjectRelation.getName()) + "QueryCustomizer");
    }

    public static String staticQueryNavigationQueryCustomizerName(StaticNavigation staticNavigation) {
        return StringUtils.capitalize(staticNavigationTargetTransferObjectType(staticNavigation).getName())
                + "Query" + StringUtils.capitalize(safeName(staticNavigation.getName()) + "QueryCustomizer");
    }

    public static String staticQueryNavigationType(StaticNavigation staticNavigation) {
        if (staticNavigation.isCollection()) {
            return staticQueryNavigationQueryCustomizerName(staticNavigation);
        } else {
            String type = namedElementReportFqName(staticNavigationTargetTransferObjectType(staticNavigation));
            if (staticNavigation.isRequired()) {
                return type;
            } else {
                return "java.util.Optional<" + type + ">";
            }
        }
    }
    */

    public static String namedElementFqName(NamedElement namedElement) {
        return namedElementPackageName(namedElement) + "." + safeName(namedElement.getName());
    }

    /*
    public static String relationQueryCustomizerFqName(TransferObjectRelation transferObjectRelation) {
        return relationQueryCustomizerPackageName(transferObjectRelation)
                + "." + relationQueryCustomizerName(transferObjectRelation);
    }

    public static String staticQueryNavigationQueryCustomizerFqName(StaticNavigation staticNavigation) {
        return staticQueryNavigationQueryCustomizerPackageName(staticNavigation)
                + "." + staticQueryNavigationQueryCustomizerName(staticNavigation);
    }

    public static String staticQueryNavigationFqType(StaticNavigation staticNavigation) {
        if (staticNavigation.isCollection()) {
            return staticQueryNavigationQueryCustomizerFqName(staticNavigation);
        } else {
            String type = namedElementReportFqName(staticNavigationTargetTransferObjectType(staticNavigation));
            if (staticNavigation.isRequired()) {
                return type;
            } else {
                return "java.util.Optional<" + type + ">";
            }
        }
    }

    public static String queryCustomizerFqName(TransferObjectType transferObjectType) {
        return queryCustomizerPackageName(transferObjectType)
                + "." + queryCustomizerName(transferObjectType);
    }

    public static String enumName(EnumerationType enumerationType) {
        return safeName(enumerationType.getName());
    }


    public static String staticQueryNavigationPackageName(StaticNavigation staticNavigation) {
        return reportPackageName() + namedElementPackageName(staticNavigation);
    }

    public static String staticQueryDataPackageName(StaticData staticData) {
        return reportPackageName() + namedElementPackageName(staticData);
    }

//    public static String dtoPackageName(NamedElement transferObjectType) {
//        return apiPackageName() + namedElementPackageName(transferObjectType);
//    }

    public static String queryCustomizerPackageName(TransferObjectType transferObjectType) {
        return reportPackageName() + namedElementPackageName(transferObjectType);
    }

    public static String relationQueryCustomizerPackageName(TransferObjectRelation transferObjectRelation) {
        return reportPackageName() + namedElementPackageName((NamedElement) transferObjectRelation.eContainer());
    }

    public static String staticQueryNavigationQueryCustomizerPackageName(StaticNavigation staticNavigation) {
        return reportPackageName() + namedElementPackageName(staticNavigation);
    }

    public static String relationTargetBareTypeDefinition(TransferObjectRelation transferObjectRelation) {
        return namedElementReportFqName(transferObjectRelation.getTarget());
    }

    public static String relationTargetAttachedTypeDefinition(TransferObjectRelation transferObjectRelation) {
        String relatedType = attachedRelationsForCreateFqName(transferObjectRelation.getTarget());
        if (transferObjectRelation.isCollection()) {
            relatedType = "java.util.List<" + relatedType + ">";
        }
        return relatedType;
    }

    public static String relationTargetTypeDefinition(TransferObjectRelation transferObjectRelation) {
        String relatedType = relationTargetBareTypeDefinition(transferObjectRelation);
        if (transferObjectRelation.isCollection()) {
            relatedType = "java.util.List<" + relatedType + ">";
        } else if (isRelationOptionalType(transferObjectRelation)) {
            relatedType = "java.util.Optional<" + relatedType + ">";
        }
        return relatedType;
    }

    public static String attributeFilterTypeName(TransferAttribute transferAttribute) {
        if (transferAttribute.getDataType() instanceof NumericType) {
            return "hu.blackbelt.judo.sdk.query.NumberFilter";
        } else if (transferAttribute.getDataType() instanceof StringType) {
            return "hu.blackbelt.judo.sdk.query.StringFilter";
        } else if (transferAttribute.getDataType() instanceof BooleanType) {
            return "hu.blackbelt.judo.sdk.query.BooleanFilter";
        } else if (transferAttribute.getDataType() instanceof DateType) {
            return "hu.blackbelt.judo.sdk.query.DateFilter";
        } else if (transferAttribute.getDataType() instanceof TimestampType) {
            return "hu.blackbelt.judo.sdk.query.TimestampFilter";
        } else if (transferAttribute.getDataType() instanceof TimeType ) {
            return "hu.blackbelt.judo.sdk.query.TimeFilter";
        } else if (transferAttribute.getDataType() instanceof EnumerationType ) {
            return "hu.blackbelt.judo.sdk.query.EnumerationFilter";
        } else {
            return null;
        }
    }
    */

    public static String enumPackageName(EnumerationType enumerationType) {
        return apiPackageName() + namedElementPackageName(enumerationType);
    }

    public static String enumFqName(EnumerationType enumerationType) {
        return enumPackageName(enumerationType) + "." + safeName(enumerationType.getName());
    }

    /*
    public static Boolean isEnum(DataType dataType) {
        return dataType instanceof EnumerationType;
    }
    */

    public static String primitiveDataTypeDefinition(Primitive dataType) {
        if (dataType instanceof StringType) {
            return "java.lang.String";
        } else if (dataType instanceof PasswordType) {
            return "java.lang.String";
        } else if (dataType instanceof BooleanType) {
            return "java.lang.Boolean";
        } else if (dataType instanceof DateType) {
            return "java.time.LocalDate";
        } else if (dataType instanceof TimestampType) {
            return "java.time.LocalDateTime";
        } else if (dataType instanceof TimeType) {
            return "java.time.LocalTime";
        } else if (dataType instanceof NumericType) {
            NumericType numericType = (NumericType) dataType;
            if (numericType.isInteger()) {
                if (numericType.getPrecision() <= 9 && numericType.getPrecision() > 0) {
                    return  "java.lang.Integer";
                } else if (numericType.getPrecision() <= 19 && numericType.getPrecision() > 9) {
                    return  "java.lang.Long";
                } else {
                    return  "java.math.BigDecimal";
                }
            } else if (numericType.isDecimal()) {
                if (numericType.getPrecision() <= 7 && numericType.getPrecision() > 0 && numericType.getScale() <= 4) {
                    return "java.lang.Float";
                } else if (numericType.getPrecision() <= 15 && numericType.getPrecision() > 7 && numericType.getScale() <= 4) {
                    return "java.lang.Double";
                } else {
                    return "java.math.BigDecimal";
                }
            }
        } else if (dataType instanceof EnumerationType) {
            return enumFqName((EnumerationType) dataType);
            //return "java.lang.String";
        } else if (dataType instanceof MeasuredType) {
            if (dataType.isInteger()) {
                return  "java.lang.Integer";
            } else if (dataType.isDecimal()) {
                return "java.math.BigDecimal";
            }
        } else if (dataType instanceof BinaryType) {
            return "hu.blackbelt.judo.dispatcher.api.FileType";
        }
        return "java.lang.Object";
    }

    public static String primitiveFactoryDefinition(Primitive dataType) {
        if (dataType instanceof StringType) {
            return "PrimitiveFactory.word(5)";
        } else if (dataType instanceof PasswordType) {
            return "PrimitiveFactory.word(25)";
        } else if (dataType instanceof BooleanType) {
            return "PrimitiveFactory.boolValue()";
        } else if (dataType instanceof DateType) {
            return "java.time.LocalDate.now().plusDays(PrimitiveFactory.intValue(1, 240))";
        } else if (dataType instanceof TimestampType) {
            return "java.time.LocalDateTime.now().plusHours(PrimitiveFactory.intValue(1, 240))";
        } else if (dataType instanceof TimeType) {
            return "java.time.LocalTime.now().plusHours(PrimitiveFactory.intValue(1, 240))";
        } else if (dataType instanceof NumericType) {
            NumericType numericType = (NumericType) dataType;
            if (numericType.isInteger()) {
                if (numericType.getPrecision() <= 9 && numericType.getPrecision() > 0) {
                    return  "PrimitiveFactory.intValue(1, 40)";
                } else if (numericType.getPrecision() <= 19 && numericType.getPrecision() > 9) {
                    return  "PrimitiveFactory.longValue(1, 40)";
                } else {
                    return  "PrimitiveFactory.bigDecimalValue(1, 40)";
                }
            } else if (numericType.isDecimal()) {
                if (numericType.getPrecision() <= 7 && numericType.getPrecision() > 0 && numericType.getScale() <= 4) {
                    return "PrimitiveFactory.doubleValue(0, 10, 2).floatValue()";
                } else if (numericType.getPrecision() <= 15 && numericType.getPrecision() > 7 && numericType.getScale() <= 4) {
                    return "PrimitiveFactory.doubleValue(0, 10, 2)";
                } else {
                    return "PrimitiveFactory.bigDecimalValue(1, 40)";
                }
            }
        } else if (dataType instanceof EnumerationType) {
            // return enumFqName((EnumerationType) dataType);
            return enumFqName((EnumerationType) dataType)
                    + ".getByOrdinal(PrimitiveFactory.intValue(0, java.util.Arrays.stream("
                    + enumFqName((EnumerationType) dataType)
                    + ".values()).map(e -> e.getOrdinal()).collect(java.util.stream.Collectors.toList()).size()-1))";
        } else if (dataType instanceof MeasuredType) {
            if (dataType.isInteger()) {
                return  "PrimitiveFactory.intValue(1, 40)";
            } else if (dataType.isDecimal()) {
                return "PrimitiveFactory.bigDecimalValue(1, 40)";
            }
        } else if (dataType instanceof BinaryType) {
            return "hu.blackbelt.judo.dispatcher.api.FileType.builder().fileName(PrimitiveFactory.word(25)).size(PrimitiveFactory.longValue(1, 40000)).build()";
        }
        return "new Object()";
    }

    /*
    public static String modelFqName(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), ".", false) +
                '.' + safeName(namedElement.getName().toLowerCase());
    }

    public static String packageNameToPath(String packageName) {
        return packageName.replaceAll("\\.", "/");
    }
    */

    public static String className(TransferObjectType transferObjectType) {
        String name = safeNamedElementOriginalNameForClassNames(transferObjectType);
        Optional<Annotation> parameterObject = transferObjectType.getAnnotations().stream()
                .filter(a -> a.getName().equals("ParameterObject")).findFirst();
        if (parameterObject.isPresent()) {
            name = name + "Parameter";
        }

        return StringUtils.capitalize(safeName(name));
    }

    public static String classFqName(TransferObjectType transferObjectType) {
        String name = namedElementReportFqName(transferObjectType);
        Optional<Annotation> parameterObject = transferObjectType.getAnnotations().stream()
                .filter(a -> a.getName().equals("ParameterObject")).findFirst();
        if (parameterObject.isPresent()) {
            name = name + "Parameter";
        }

        return safeName(name);
    }

    /*
    public static String attributeParameterTypeName(TransferAttribute transferAttribute) {
        if (isParametrizedAttribute(transferAttribute)) {
            TransferObjectType parameterType = ((PrimitiveAccessor) transferAttribute.getBinding())
                    .getGetterExpression().getParameterType();
            return namedElementFqName(parameterType);
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) transferAttribute.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false) + "."
                    + PsmUtils.NAMESPACE_SEPARATOR + transferAttribute.getName());
        }
    }
    */

    public static String attributeTargetBareTypeDefinition(TransferAttribute transferAttribute) {
        return primitiveDataTypeDefinition(transferAttribute.getDataType());
    }

    public static String attributeFactoryDefinition(TransferAttribute transferAttribute) {
        return primitiveFactoryDefinition(transferAttribute.getDataType());
    }

    public static String attributeTargetTypeDefinition(TransferAttribute transferAttribute) {
        String relatedType = attributeTargetBareTypeDefinition(transferAttribute);
        if (isOptionalAttribute(transferAttribute)) {
            relatedType = "java.util.Optional<" + relatedType + ">";
        }
        return relatedType;
    }

    /*
    public static String queryCustomizerName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()) + "QueryCustomizer");
    }

    public static String staticQueryNavigationTargetTypeName(StaticNavigation staticNavigation) {
        return StringUtils.capitalize(className(staticNavigationTargetTransferObjectType(staticNavigation)));
    }

    public static String staticQueryNavigationTargetTypeFqName(StaticNavigation staticNavigation) {
        return namedElementApiPackageName(staticNavigationTargetTransferObjectType(staticNavigation)) + "." +
                staticQueryNavigationTargetTypeName(staticNavigation);
    }

    public static String staticQueryNavigationParameterTypeName(StaticNavigation staticNavigation) {
        return className(staticNavigationParameterType(staticNavigation));
    }

    public static String staticQueryNavigationParameterTypeFqName(StaticNavigation staticNavigation) {
        return namedElementApiPackageName((NamedElement) staticNavigationParameterType(staticNavigation)) + "." +
                staticQueryNavigationParameterTypeName(staticNavigation);
    }

    public static String staticQueryDataParameterTypeName(StaticData staticData) {
        return className(staticDataParameterType(staticData));
    }

    public static String staticQueryDataParameterTypeFqName(StaticData staticData) {
        return namedElementApiPackageName(staticDataParameterType(staticData)) + "." +
                className(staticDataParameterType(staticData));
    }

    public static String relationParameterTypeName(TransferObjectRelation transferObjectRelation) {
        return className(relationParameterType(transferObjectRelation));
    }

    public static String relationParameterTypeFqName(TransferObjectRelation transferObjectRelation) {
        return namedElementApiPackageName((NamedElement) relationParameterType(transferObjectRelation)) + "." +
                className(relationParameterType(transferObjectRelation));
    }

    public static String exceptionClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Exception";
    }

    public static String exceptionClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Exception";
    }

    public static String maskClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Mask";
    }

    public static String maskClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Mask";
    }

    public static String builderClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Builder";
    }

    public static String builderClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Builder";
    }

    public static String identifierClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Identifier";
    }

    public static String identifierClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Identifier";
    }

    public static String attributeClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Attribute";
    }

    public static String attributeClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Attribute";
    }

    public static String referenceClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Reference";
    }

    public static String referenceClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Reference";
    }

    public static String operationClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Operation";
    }

    public static String operationClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Operation";
    }

    public static String initializerClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Initializer";
    }

    public static String initializerClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Initializer";
    }

    public static String attachedRelationsForCreateName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "AttachedRelationsForCreate";
    }

    public static String attachedRelationsForCreateFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "AttachedRelationsForCreate";
    }

    public static String attachedRelationsForCreateBuilderName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "AttachedRelationsForCreateBuilder";
    }

    public static String attachedRelationsForCreateBuilderFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "AttachedRelationsForCreateBuilder";
    }

     */


    public enum MyEnum implements hu.blackbelt.judo.sdk.Enumeration {
        Atomic(0, "Atomic"),
        Bombastic(1, "Bombastic"),
        Crazy(2, "Crazy")
        ;

        private int __ordinal;
        private String __name;

        MyEnum(int __ordinal, String __name) {
            this.__ordinal = __ordinal;
            this.__name = __name;
        }

        public static MyEnum getByOrdinal(java.lang.Integer ordinal) {
            if (ordinal == null) {
                throw new java.lang.IllegalArgumentException("Invalid ordinal: null");
            }
            return switch (ordinal) {
                case 0 -> Atomic;
                case 1 -> Bombastic;
                case 2 -> Crazy;
                default -> throw new java.lang.IllegalArgumentException("Invalid ordinal: " + ordinal);
            };
        }

        @Override
        public String getName() { return __name; }

        @Override
        public int getOrdinal() { return __ordinal; }

        @Override
        public String getFqName() {
            return "MappedTransferFilter::MappedTransferFilter::MyEnum#" + getName();
        }
    }
}
