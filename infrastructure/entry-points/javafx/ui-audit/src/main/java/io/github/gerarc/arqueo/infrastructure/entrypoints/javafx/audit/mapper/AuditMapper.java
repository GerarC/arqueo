package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.mapper;

import java.time.format.DateTimeFormatter;
import java.time.YearMonth;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.audit.model.*;
import io.github.gerarc.arqueo.domain.audit.model.AuditDocument;
import io.github.gerarc.arqueo.domain.audit.model.AuditIssue;
import io.github.gerarc.arqueo.domain.audit.model.AuditReport;
import io.github.gerarc.arqueo.domain.audit.model.BalanceJump;
import io.github.gerarc.arqueo.domain.audit.model.DuplicateGroup;
import io.github.gerarc.arqueo.domain.audit.model.FlaggedMovement;
import io.github.gerarc.arqueo.domain.audit.model.StatementCheck;
import io.github.gerarc.arqueo.domain.importing.model.Severity;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ToneMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.util.Map;
import java.util.stream.Collectors;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditMapperConstants.HASH_PREFIX;

/** Turns an audit report into the view model of the Documents, Reconciliation and Audit views. */
public final class AuditMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final EnumLabels labels;
    private final CodeMessages codes;
    private final Function<UUID, Optional<String>> accountLabel;

    public AuditMapper(Messages messages, DisplayFormats formats, EnumLabels labels,
            Function<UUID, Optional<String>> accountLabel) {
        this.messages = messages;
        this.formats = formats;
        this.labels = labels;
        this.codes = new CodeMessages(messages);
        this.accountLabel = accountLabel;
    }

    public AuditVm map(AuditReport report) {
        return new AuditVm(
                report.documents().stream().map(document -> document(document, names(report))).toList(),
                report.issues().stream().map(issue -> issue(issue, names(report))).toList(),
                report.statements().stream().map(this::statement).toList(),
                report.jumps().stream().map(this::jump).toList(),
                report.duplicates().stream().map(this::duplicate).toList(),
                report.unclassified().stream().map(this::flagged).toList(),
                report.withoutLiveSource().stream().map(this::flagged).toList(),
                report.alerts(), report.errorIssues(), report.rejectedDocuments(), report.unchainedStatements(),
                report.severe());
    }

    /** A document is named by the account and period of its statements; only one that has none shows its code. */
    private Map<String, String> names(AuditReport report) {
        return report.statements().stream().collect(Collectors.toMap(StatementCheck::sha256,
                check -> label(check.accountId()) + " · " + period(check.period()),
                (first, second) -> first));
    }

    private static String name(String sha256, Map<String, String> names) {
        return names.getOrDefault(sha256, prefix(sha256));
    }

    /** A read document with no statement in the period is named by what read it, not only by its code. */
    private String documentName(AuditDocument document, Map<String, String> names) {
        String code = prefix(document.sha256());
        return names.getOrDefault(document.sha256(), document.parserId() == null ? code
                : messages.get("audit.document.outside", labels.parser(document.parserId()), code));
    }

    private DocumentVm document(AuditDocument document, Map<String, String> names) {
        return new DocumentVm(documentName(document, names), labels.documentStatus(document.status()),
                ToneMapper.tone(document.status()),
                document.parserId() == null ? "" : labels.parser(document.parserId()),
                document.attempts());
    }

    private IssueVm issue(AuditIssue issue, Map<String, String> names) {
        boolean error = issue.severity() == Severity.ERROR;
        return new IssueVm(name(issue.sha256(), names),
                messages.get(error ? "audit.severity.error" : "audit.severity.warning"),
                error ? Tone.DANGER : Tone.WARNING, codes.describe(issue.code(), issue.params()));
    }

    private StatementVm statement(StatementCheck check) {
        Optional<BigDecimal> difference = check.difference();
        String chainText;
        Tone chainTone;
        if (difference.isEmpty()) {
            chainText = messages.get("audit.chain.none");
            chainTone = Tone.NEUTRAL;
        } else if (check.chains()) {
            chainText = messages.get("audit.chain.ok");
            chainTone = Tone.SUCCESS;
        } else {
            chainText = messages.get("audit.chain.broken");
            chainTone = Tone.WARNING;
        }
        return new StatementVm(
                period(check.period()),
                label(check.accountId()), labels.accountKind(check.kind()), labels.parser(check.parserId()),
                labels.reconciliation(check.reconciliation()), ToneMapper.tone(check.reconciliation()),
                prefix(check.sha256()),
                check.opening().map(value -> money(value, check)).orElse("-"),
                money(check.net(), check), money(check.closing(), check),
                difference.map(value -> money(value, check)).orElse("-"), chainText, chainTone);
    }

    private JumpVm jump(BalanceJump jump) {
        return new JumpVm(formats.date(jump.date()), label(jump.accountId()), jump.description(),
                formats.money(jump.expected()), formats.money(jump.printed()), formats.money(jump.difference()));
    }

    private DuplicateVm duplicate(DuplicateGroup group) {
        return new DuplicateVm(formats.date(group.date()), label(group.accountId()), group.description(),
                formats.money(group.amount()), group.count());
    }

    private FlaggedVm flagged(FlaggedMovement movement) {
        return new FlaggedVm(formats.date(movement.date()), label(movement.accountId()), movement.description(),
                labels.transactionType(movement.type()), formats.money(movement.amount()));
    }

    private String money(BigDecimal value, StatementCheck check) {
        return formats.money(new Money(value, check.currency()));
    }

    private String label(UUID accountId) {
        return accountLabel.apply(accountId).orElseGet(() -> messages.get("transfers.account.unknown"));
    }

    private static String prefix(String sha256) {
        return sha256.length() <= HASH_PREFIX ? sha256 : sha256.substring(0, HASH_PREFIX);
    }

    /** A whole calendar month is named by the month, which is how most statements come. */
    private String period(StatementPeriod period) {
        YearMonth month = YearMonth.from(period.from());
        return period.from().equals(month.atDay(1)) && period.to().equals(month.atEndOfMonth())
                ? DateTimeFormatter.ofPattern("MMM yyyy", formats.formatLocale()).format(month)
                : formats.date(period.from()) + " - " + formats.date(period.to());
    }
}
