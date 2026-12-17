package com.mindfire.banking.dto.response;

import com.mindfire.banking.entity.TransactionRecord;
import com.mindfire.banking.enums.AccountType;
import com.mindfire.banking.enums.TransactionType;
import com.mindfire.banking.exception.ErrorCode;
import com.mindfire.banking.support.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the small logic inside the response records: page maths, the envelope and the
 * entity-to-DTO copies.
 */
class ResponseDtoTest {

    /**
     * Total pages rounds up, and zero items means zero pages.
     *
     * @param total         number of items
     * @param size          page size
     * @param expectedPages pages expected
     */
    @ParameterizedTest(name = "{0} items, size {1} -> {2} pages")
    @CsvSource({"0, 20, 0", "1, 20, 1", "20, 20, 1", "21, 20, 2", "100, 10, 10"})
    void pageResponseCountsPages(long total, int size, int expectedPages) {
        PageResponse<String> page = PageResponse.of(List.of(), 0, size, total);

        assertThat(page.totalPages()).isEqualTo(expectedPages);
        assertThat(page.totalElements()).isEqualTo(total);
    }

    /**
     * A success envelope has data and no error fields.
     */
    @Test
    void successEnvelopeHasDataAndNoError() {
        ApiResponse<String> response = ApiResponse.success("Done", "payload");

        assertThat(response.success()).isTrue();
        assertThat(response.data()).isEqualTo("payload");
        assertThat(response.errorCode()).isNull();
        assertThat(response.timestamp()).isNotNull();
    }

    /**
     * A failure envelope has the error code and path, and no data.
     */
    @Test
    void failureEnvelopeHasErrorAndNoData() {
        ApiResponse<Void> response = ApiResponse.failure(ErrorCode.RESOURCE_NOT_FOUND, "Missing", "/x", null);

        assertThat(response.success()).isFalse();
        assertThat(response.errorCode()).isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);
        assertThat(response.path()).isEqualTo("/x");
        assertThat(response.data()).isNull();
    }

    /**
     * The account DTO copies every public field.
     */
    @Test
    void accountResponseCopiesTheEntity() {
        AccountResponse response = AccountResponse.from(
                TestData.account(1L, TestData.ACCOUNT_NUMBER, 7L, AccountType.SAVINGS, "5000.00"));

        assertThat(response.accountNumber()).isEqualTo(TestData.ACCOUNT_NUMBER);
        assertThat(response.customerId()).isEqualTo(7L);
        assertThat(response.balance()).isEqualByComparingTo("5000.00");
    }

    /**
     * A transfer DTO takes the receiver from the counterparty column.
     */
    @Test
    void transferResponseUsesCounterpartyAsReceiver() {
        TransactionRecord transferOut = TestData.transactionRecord(5L, TransactionType.TRANSFER_OUT, "500.00", "4500.00");
        transferOut.setCounterpartyAccountNumber(TestData.OTHER_ACCOUNT_NUMBER);

        TransferResponse response = TransferResponse.from(transferOut, TestData.ACCOUNT_NUMBER);

        assertThat(response.fromAccountNumber()).isEqualTo(TestData.ACCOUNT_NUMBER);
        assertThat(response.toAccountNumber()).isEqualTo(TestData.OTHER_ACCOUNT_NUMBER);
        assertThat(response.fromBalanceAfter()).isEqualByComparingTo("4500.00");
    }
}
