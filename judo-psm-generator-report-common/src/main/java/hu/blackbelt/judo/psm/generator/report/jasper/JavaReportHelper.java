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

import java.util.List;
import java.util.Optional;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.measure.MeasuredType;
import hu.blackbelt.judo.meta.psm.namespace.Annotation;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.BinaryType;
import hu.blackbelt.judo.meta.psm.type.BooleanType;
import hu.blackbelt.judo.meta.psm.type.DateType;
import hu.blackbelt.judo.meta.psm.type.EnumerationType;
import hu.blackbelt.judo.meta.psm.type.NumericType;
import hu.blackbelt.judo.meta.psm.type.PasswordType;
import hu.blackbelt.judo.meta.psm.type.Primitive;
import hu.blackbelt.judo.meta.psm.type.StringType;
import hu.blackbelt.judo.meta.psm.type.TimeType;
import hu.blackbelt.judo.meta.psm.type.TimestampType;

import static hu.blackbelt.judo.psm.generator.report.jasper.AttributeHelper.isOptionalAttribute;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaNamespaceHelper.namedElementApiPackageName;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaNamespaceHelper.namedElementPackageName;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaNamespaceHelper.namedElementParentPath;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaNamespaceHelper.safeName;
import static hu.blackbelt.judo.psm.generator.report.jasper.JavaNamespaceHelper.safeNamedElementOriginalNameForClassNames;
import static hu.blackbelt.judo.psm.generator.report.jasper.UUIDType5.NAMESPACE_URL;

@TemplateHelper
public class JavaReportHelper extends StaticMethodValueResolver {

    public static String apiPackageName() {
        return (StoredVariableHelper.getApiPrefixLocal().equals("")
                ? ""
                : StoredVariableHelper.getApiPrefixLocal() + ".");
    }

    public static String reportPackageName() {
        return (StoredVariableHelper.getReportPrefixLocal().equals("")
                ? ""
                : StoredVariableHelper.getReportPrefixLocal() + ".");
    }

    public static String reportFqNameFilter() {
        return (StoredVariableHelper.getReportFqNameFilterLocal() == null
                ? ""
                : StoredVariableHelper.getReportFqNameFilterLocal());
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

    public static String namedElementJasperParentPath(NamedElement namedElement) {
        return namedElementParentPath(namedElement);
    }

    public static String dtoName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()));
    }

    public static String dtoFqName(TransferObjectType transferObjectType) {
        return namedElementApiPackageName(transferObjectType) + "." + dtoName(transferObjectType);
    }

    public static String namedElementFqName(NamedElement namedElement) {
        return namedElementPackageName(namedElement) + "." + safeName(namedElement.getName());
    }

    public static String enumPackageName(EnumerationType enumerationType) {
        return apiPackageName() + namedElementPackageName(enumerationType);
    }

    public static String enumFqName(EnumerationType enumerationType) {
        return enumPackageName(enumerationType) + "." + safeName(enumerationType.getName());
    }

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
            return enumFqName((EnumerationType) dataType) + ".getByOrdinal(" +
                    "java.util.Arrays.stream(" + enumFqName((EnumerationType) dataType) + ".values()).map(l -> l.getOrdinal()).collect(java.util.stream.Collectors.toList())" +
                    ".get(PrimitiveFactory.intValue(0, " + enumFqName((EnumerationType) dataType) + ".values().length - 1)))";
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

    public static String className(TransferObjectType transferObjectType) {
        String name = safeNamedElementOriginalNameForClassNames(transferObjectType);
        Optional<Annotation> parameterObject = transferObjectType.getAnnotations().stream()
                .filter(a -> a.getName().equals("ParameterObject")).findFirst();
        if (parameterObject.isPresent()) {
            name = name + "Parameter";
        }

        return StringUtils.capitalize(safeName(name));
    }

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

    public static String transferUuid5(TransferObjectType transferObjectType, String selector) {
        return UUIDType5.nameUUIDFromNamespaceAndString(NAMESPACE_URL, namedElementFqName(transferObjectType) + "/" + selector).toString();
    }

    public static String relationUuid5(TransferObjectRelation relation, String selector) {
        return UUIDType5.nameUUIDFromNamespaceAndString(NAMESPACE_URL, namedElementFqName((TransferObjectType) relation.eContainer()) + "." + relation.getName() + "/" + selector).toString();
    }

    public static String curly(String string) {
        return "{" + string + "}";
    }
}

