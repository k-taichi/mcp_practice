$(function () {
    const inputField = $('#inputField');
    const ajaxButton = $('#ajaxButton');
    const outputField = $('#outputField');
    const toolOutput = $('#toolOutput');

    $('.examples button').on('click', function () {
        inputField.val($(this).data('question')).trigger('focus');
    });

    $('#questionForm').on('submit', function (event) {
        event.preventDefault();
        const question = inputField.val().trim();
        if (ajaxButton.prop('disabled')) {
            return;
        }
        if (!question) {
            outputField.text('質問を入力してください。');
            inputField.trigger('focus');
            return;
        }

        ajaxButton.prop('disabled', true).text('確認中');
        outputField.text('回答を取得しています…');
        toolOutput.empty();

        $.ajax({
            url: '/send',
            type: 'POST',
            contentType: 'application/json;charset=UTF-8',
            dataType: 'json',
            data: JSON.stringify({question: question})
        }).done(function (response) {
            outputField.text(response.answer || '回答を取得できませんでした。');

            if (!response.mcpCalls.length) {
                toolOutput.text('この回答ではMCPツールは呼び出されませんでした。');
                return;
            }
            response.mcpCalls.forEach(function (call) {
                const entry = $('<article>').addClass('tool-call');
                $('<code>').addClass('tool-name').text(call.toolName).appendTo(entry);
                $('<pre>').text(call.input).appendTo(entry);
                $('<p>').text(formatToolResult(call.result)).appendTo(entry);
                toolOutput.append(entry);
            });
        }).fail(function (xhr) {
            outputField.text(xhr.status === 400
                ? '質問は1〜500文字で入力してください。'
                : '回答を取得できませんでした。アプリのログを確認してください。');
            toolOutput.text('実行結果を取得できませんでした。');
        }).always(function () {
            ajaxButton.prop('disabled', false).text('送信');
        });
    });

    function formatToolResult(result) {
        try {
            const value = JSON.parse(result);
            if (typeof value === 'string') {
                return value;
            }
            const content = Array.isArray(value) ? value : value?.content;
            return Array.isArray(content) && content.every(item => item?.type === 'text')
                ? content.map(item => item.text).join('\n')
                : result;
        } catch {
            return result;
        }
    }
});
