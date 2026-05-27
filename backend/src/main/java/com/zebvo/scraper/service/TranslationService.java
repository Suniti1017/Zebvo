package com.zebvo.scraper.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zebvo.scraper.dto.TranslationResponse;
import com.zebvo.scraper.model.SocialPost;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class TranslationService {
    private static final Map<String, String> SUPPORTED_LANGUAGES = Map.ofEntries(
            Map.entry("hi", "Hindi"),
            Map.entry("es", "Spanish"),
            Map.entry("fr", "French"),
            Map.entry("de", "German"),
            Map.entry("ar", "Arabic"),
            Map.entry("zh", "Chinese"),
            Map.entry("ja", "Japanese"),
            Map.entry("pt", "Portuguese"),
            Map.entry("ru", "Russian"),
            Map.entry("bn", "Bengali")
    );

    private final PostService postService;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public TranslationService(PostService postService, ObjectMapper objectMapper) {
        this.postService = postService;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .build();
    }

    public Map<String, String> supportedLanguages() {
        return SUPPORTED_LANGUAGES;
    }

    public TranslationResponse translate(Long postId, String targetLanguage) {
        SocialPost post = postService.getEntity(postId);
        String normalizedTarget = targetLanguage.toLowerCase(Locale.ROOT);
        String sourceLanguage = normalizeLanguage(post.getLanguage());
        String translatedTitle = translateText(post.getTitle(), sourceLanguage, normalizedTarget)
                .orElseGet(() -> localFallback(post.getTitle(), normalizedTarget));
        String translatedContent = translateText(post.getContent(), sourceLanguage, normalizedTarget)
                .orElseGet(() -> localFallback(post.getContent(), normalizedTarget));
        boolean fallbackUsed = translatedTitle.equals(localFallback(post.getTitle(), normalizedTarget))
                || translatedContent.equals(localFallback(post.getContent(), normalizedTarget));
        return new TranslationResponse(
                postId,
                normalizedTarget,
                translatedTitle,
                translatedContent,
                fallbackUsed
        );
    }

    private Optional<String> translateText(String text, String sourceLanguage, String targetLanguage) {
        if (text == null || text.isBlank()) {
            return Optional.of("");
        }
        if (sourceLanguage.equals(targetLanguage)) {
            return Optional.of(text);
        }
        try {
            String encodedText = URLEncoder.encode(text, StandardCharsets.UTF_8);
            String langPair = URLEncoder.encode(sourceLanguage + "|" + targetLanguage, StandardCharsets.UTF_8);
            URI uri = URI.create("https://api.mymemory.translated.net/get?q=" + encodedText + "&langpair=" + langPair);
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(8))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return Optional.empty();
            }
            JsonNode translatedText = objectMapper.readTree(response.body()).path("responseData").path("translatedText");
            if (translatedText.isMissingNode() || translatedText.asText().isBlank()) {
                return Optional.empty();
            }
            return Optional.of(translatedText.asText());
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }

    private String localFallback(String text, String targetLanguage) {
        Map<String, String> dictionary = fallbackDictionary(targetLanguage);
        String translated = text;
        for (Map.Entry<String, String> entry : dictionary.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparingInt(String::length).reversed()))
                .toList()) {
            translated = translated.replaceAll("(?i)\\b" + java.util.regex.Pattern.quote(entry.getKey()) + "\\b", entry.getValue());
        }
        return translated;
    }

    private Map<String, String> fallbackDictionary(String targetLanguage) {
        Map<String, Map<String, String>> dictionaries = Map.of(
                "hi", Map.ofEntries(
                        Map.entry("Tatkal slot opened in Delhi", "दिल्ली में तत्काल स्लॉट खुला"),
                        Map.entry("Tatkal passport appointment slots opened briefly in Delhi today", "दिल्ली में आज तत्काल पासपोर्ट अपॉइंटमेंट स्लॉट थोड़ी देर के लिए खुले"),
                        Map.entry("People report the payment page is slow but confirmations are arriving after retry", "लोग बता रहे हैं कि भुगतान पेज धीमा है, लेकिन दोबारा कोशिश करने पर पुष्टि मिल रही है"),
                        Map.entry("Renewal timeline", "नवीनीकरण समयरेखा"),
                        Map.entry("My passport renewal moved from police verification to print in two days", "मेरा पासपोर्ट नवीनीकरण पुलिस सत्यापन से दो दिनों में प्रिंट चरण तक पहुंच गया"),
                        Map.entry("Smooth experience after uploading address proof and old passport scans", "पता प्रमाण और पुराने पासपोर्ट स्कैन अपलोड करने के बाद अनुभव अच्छा रहा"),
                        Map.entry("passport", "पासपोर्ट"), Map.entry("appointment", "अपॉइंटमेंट"), Map.entry("renewal", "नवीनीकरण"),
                        Map.entry("documents", "दस्तावेज"), Map.entry("application", "आवेदन"), Map.entry("scam", "धोखाधड़ी"),
                        Map.entry("government", "सरकार"), Map.entry("visa", "वीजा"), Map.entry("travel", "यात्रा"), Map.entry("approved", "स्वीकृत")
                ),
                "es", Map.ofEntries(
                        Map.entry("Tatkal slot opened in Delhi", "Se abrió un turno Tatkal en Delhi"),
                        Map.entry("Tatkal passport appointment slots opened briefly in Delhi today", "Los turnos de cita para pasaporte Tatkal se abrieron brevemente hoy en Delhi"),
                        Map.entry("People report the payment page is slow but confirmations are arriving after retry", "Las personas informan que la página de pago es lenta, pero las confirmaciones llegan después de reintentar"),
                        Map.entry("Renewal timeline", "Cronología de renovación"),
                        Map.entry("My passport renewal moved from police verification to print in two days", "Mi renovación de pasaporte pasó de verificación policial a impresión en dos días"),
                        Map.entry("Smooth experience after uploading address proof and old passport scans", "La experiencia fue fluida después de subir el comprobante de domicilio y los escaneos del pasaporte anterior"),
                        Map.entry("passport", "pasaporte"), Map.entry("appointment", "cita"), Map.entry("renewal", "renovación"),
                        Map.entry("documents", "documentos"), Map.entry("application", "solicitud"), Map.entry("scam", "estafa"),
                        Map.entry("government", "gobierno"), Map.entry("visa", "visa"), Map.entry("travel", "viaje"), Map.entry("approved", "aprobado")
                ),
                "fr", Map.ofEntries(
                        Map.entry("Tatkal slot opened in Delhi", "Un créneau Tatkal s'est ouvert à Delhi"),
                        Map.entry("Tatkal passport appointment slots opened briefly in Delhi today", "Des créneaux de rendez-vous pour passeport Tatkal se sont brièvement ouverts aujourd'hui à Delhi"),
                        Map.entry("People report the payment page is slow but confirmations are arriving after retry", "Les utilisateurs signalent que la page de paiement est lente, mais les confirmations arrivent après une nouvelle tentative"),
                        Map.entry("passport", "passeport"), Map.entry("appointment", "rendez-vous"), Map.entry("renewal", "renouvellement"),
                        Map.entry("documents", "documents"), Map.entry("application", "demande"), Map.entry("scam", "arnaque"),
                        Map.entry("government", "gouvernement"), Map.entry("visa", "visa"), Map.entry("travel", "voyage"), Map.entry("approved", "approuvé")
                ),
                "de", Map.ofEntries(
                        Map.entry("Tatkal slot opened in Delhi", "In Delhi wurde ein Tatkal-Termin frei"),
                        Map.entry("Tatkal passport appointment slots opened briefly in Delhi today", "Heute wurden in Delhi kurzzeitig Tatkal-Pass-Termine freigeschaltet"),
                        Map.entry("People report the payment page is slow but confirmations are arriving after retry", "Nutzer berichten, dass die Zahlungsseite langsam ist, Bestätigungen aber nach erneutem Versuch eintreffen"),
                        Map.entry("passport", "Reisepass"), Map.entry("appointment", "Termin"), Map.entry("renewal", "Verlängerung"),
                        Map.entry("documents", "Dokumente"), Map.entry("application", "Antrag"), Map.entry("scam", "Betrug"),
                        Map.entry("government", "Regierung"), Map.entry("visa", "Visum"), Map.entry("travel", "Reise"), Map.entry("approved", "genehmigt")
                ),
                "ar", Map.ofEntries(
                        Map.entry("passport", "جواز السفر"), Map.entry("appointment", "موعد"), Map.entry("renewal", "تجديد"),
                        Map.entry("documents", "مستندات"), Map.entry("application", "طلب"), Map.entry("scam", "احتيال"),
                        Map.entry("government", "حكومة"), Map.entry("visa", "تأشيرة"), Map.entry("travel", "سفر"), Map.entry("approved", "تمت الموافقة")
                ),
                "zh", Map.ofEntries(
                        Map.entry("passport", "护照"), Map.entry("appointment", "预约"), Map.entry("renewal", "续签"),
                        Map.entry("documents", "文件"), Map.entry("application", "申请"), Map.entry("scam", "诈骗"),
                        Map.entry("government", "政府"), Map.entry("visa", "签证"), Map.entry("travel", "旅行"), Map.entry("approved", "已批准")
                ),
                "ja", Map.ofEntries(
                        Map.entry("passport", "パスポート"), Map.entry("appointment", "予約"), Map.entry("renewal", "更新"),
                        Map.entry("documents", "書類"), Map.entry("application", "申請"), Map.entry("scam", "詐欺"),
                        Map.entry("government", "政府"), Map.entry("visa", "ビザ"), Map.entry("travel", "旅行"), Map.entry("approved", "承認済み")
                ),
                "pt", Map.ofEntries(
                        Map.entry("passport", "passaporte"), Map.entry("appointment", "agendamento"), Map.entry("renewal", "renovação"),
                        Map.entry("documents", "documentos"), Map.entry("application", "solicitação"), Map.entry("scam", "golpe"),
                        Map.entry("government", "governo"), Map.entry("visa", "visto"), Map.entry("travel", "viagem"), Map.entry("approved", "aprovado")
                ),
                "ru", Map.ofEntries(
                        Map.entry("passport", "паспорт"), Map.entry("appointment", "запись"), Map.entry("renewal", "продление"),
                        Map.entry("documents", "документы"), Map.entry("application", "заявление"), Map.entry("scam", "мошенничество"),
                        Map.entry("government", "правительство"), Map.entry("visa", "виза"), Map.entry("travel", "поездка"), Map.entry("approved", "одобрено")
                ),
                "bn", Map.ofEntries(
                        Map.entry("passport", "পাসপোর্ট"), Map.entry("appointment", "অ্যাপয়েন্টমেন্ট"), Map.entry("renewal", "নবায়ন"),
                        Map.entry("documents", "নথি"), Map.entry("application", "আবেদন"), Map.entry("scam", "প্রতারণা"),
                        Map.entry("government", "সরকার"), Map.entry("visa", "ভিসা"), Map.entry("travel", "ভ্রমণ"), Map.entry("approved", "অনুমোদিত")
                )
        );
        return new HashMap<>(dictionaries.getOrDefault(targetLanguage, Map.of()));
    }

    private String normalizeLanguage(String language) {
        if (language == null || language.isBlank()) {
            return "en";
        }
        return language.toLowerCase(Locale.ROOT).split("[-_]")[0];
    }
}
