package uz.uzum.insurance.common.logging.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.experimental.UtilityClass;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

import static java.util.Map.entry;

@UtilityClass
public class FieldsMasker {

    private static final String FILTERED_SENSITIVE_PLACEHOLDER = "[FILTERED]";

    private static final Map<String, Function<String, String>> SENSITIVE_MASKER = Map.ofEntries(
            entry("token", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("password", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("jwttoken", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("uzumtoken", v -> FILTERED_SENSITIVE_PLACEHOLDER),

            entry("pan", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("encryptedPan", v -> FILTERED_SENSITIVE_PLACEHOLDER),

            entry("senderaccount", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("sendermfo", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("receiveraccount", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("receivermfo", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("receiverinn", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("invtin", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("invpaymentaccount", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("invmfo", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("rmfo", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("mfo", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("smfo", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("mfoname", v -> FILTERED_SENSITIVE_PLACEHOLDER),

            entry("sender", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("receiver", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("senderexp", v -> FILTERED_SENSITIVE_PLACEHOLDER),

            entry("primaryaccountnumber", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("ownername", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("cardholdername", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("holdername", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("servicecode", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("pin", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("cvv", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("pinfl", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("invpinfl", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("inn", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("invoicetin", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("passportid", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("passportserial", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("passportnumber", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("passportcode", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("passportexpirydate", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("expiry", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("oldPassword", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("newPassword", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("expdate", v -> FILTERED_SENSITIVE_PLACEHOLDER),
            entry("expirydate", v -> FILTERED_SENSITIVE_PLACEHOLDER)
    );


    public JsonNode maskSensitiveContent(JsonNode jsonNode) {
        if (jsonNode == null || jsonNode.isNull()) {
            return jsonNode;
        }
        JsonNode copiedNode = jsonNode.deepCopy();
        maskNodeRecursively(copiedNode, SENSITIVE_MASKER);
        return copiedNode;
    }

    public JsonNode maskPassportDetailsContent(JsonNode jsonNode) {
        if (jsonNode == null || jsonNode.isNull()) {
            return jsonNode;
        }
        Map<String, Function<String, String>> specialRules = new HashMap<>(SENSITIVE_MASKER);
        specialRules.put("number", v -> FILTERED_SENSITIVE_PLACEHOLDER);
        specialRules.put("fullName", v -> FILTERED_SENSITIVE_PLACEHOLDER);

        JsonNode copiedNode = jsonNode.deepCopy();
        maskNodeRecursively(copiedNode, specialRules);
        return copiedNode;
    }

    private void maskNodeRecursively(JsonNode node, Map<String, Function<String, String>> rules) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                String fieldName = field.getKey();
                JsonNode fieldValue = field.getValue();

                if (rules.containsKey(fieldName.toLowerCase())) {
                    String maskedValue = rules.get(fieldName.toLowerCase()).apply(fieldValue.asText());
                    ((ObjectNode) node).put(fieldName, maskedValue);
                } else if (fieldValue.isContainerNode()) {
                    maskNodeRecursively(fieldValue, rules);
                }
            }
        } else if (node.isArray()) {
            for (JsonNode element : node) {
                maskNodeRecursively(element, rules);
            }
        }
    }
}
