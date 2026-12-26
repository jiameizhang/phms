document.addEventListener('DOMContentLoaded', function() {
  // 获取咨询按钮和模态框
  const consultBtn = document.getElementById('consult-btn');
  const consultModal = new bootstrap.Modal(document.getElementById('consultModal'));
  
  // 点击咨询按钮打开模态框
  consultBtn.addEventListener('click', function() {
    consultModal.show();
  });

  // 发送问题逻辑
  const sendQuestionBtn = document.getElementById('sendQuestion');
  const userQuestionInput = document.getElementById('userQuestion');
  const chatMessages = document.getElementById('chatMessages');

  sendQuestionBtn.addEventListener('click', sendQuestion);
  userQuestionInput.addEventListener('keypress', function(e) {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      sendQuestion();
    }
  });

  function sendQuestion() {
    const question = userQuestionInput.value.trim();
    if (!question) return;

    // 添加用户消息到聊天框
    addMessage(question, 'user');
    userQuestionInput.value = '';
    
    // 显示"正在思考..."消息
    const thinkingMsg = addMessage('正在思考...', 'ai');
    
    // 发送问题到后端
    fetch('/api/ai/ask', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(question)
    })
    .then(response => response.text())
    .then(answer => {
      // 清理回答内容，去除多余的符号
      const cleanedAnswer = cleanAIResponse(answer);
      // 替换"正在思考..."消息为实际回答
      thinkingMsg.textContent = cleanedAnswer;
      thinkingMsg.classList.remove('thinking');
    })
    .catch(error => {
      console.error('Error:', error);
      thinkingMsg.innerHTML = '抱歉，获取回答时出错，请稍后再试。';
      thinkingMsg.classList.remove('thinking');
    });
  }

  function addMessage(content, sender) {
    const messageDiv = document.createElement('div');
    messageDiv.classList.add('chat-message', sender + '-message');
    messageDiv.textContent = content;
    
    if (sender === 'ai') {
      messageDiv.classList.add('thinking');
    }
    
    chatMessages.appendChild(messageDiv);
    chatMessages.scrollTop = chatMessages.scrollHeight;
    return messageDiv;
  }

  // 清理 AI 返回的内容
  function cleanAIResponse(response) {
    // 去除所有 `###` 和 `**` 符号
    const cleanedResponse = response.replace(/###|\*\*/g, '');
    return cleanedResponse;
  }
});
$(document).ready(function () {
    // 加载通知和资讯
    loadNotices(5);
    loadInforms(5);

    // 监听点击事件，显示通知详情弹框
    $(document).on('click', '.notice-link', function (event) {
        event.preventDefault(); // 防止默认行为
        var noticeId = $(this).data('id'); // 获取通知ID
        showNoticeDetail(noticeId); // 展示通知详情
    });

    // 监听点击事件，显示Inform详情弹框
    $(document).on('click', '.inform-link', function (event) {
        event.preventDefault(); // 防止默认行为
        var informId = $(this).data('id'); // 获取Inform ID
        showInformDetail(informId); // 展示Inform详情
    });
    
    // 监听关闭按钮事件
    $(document).on('click', '[data-dismiss="modal"]', function () {
        $('#noticeModal').modal('hide');
        $('#informModal').modal('hide');
    });

    // 如果是隐藏模态框的操作
    $('#noticeModal').on('hidden.bs.modal', function () {
        console.log('Notice Modal closed!');
    });

    $('#informModal').on('hidden.bs.modal', function () {
        console.log('Inform Modal closed!');
    });
});

// 加载通知列表（前5条）
function loadNotices(limit) {
    $.ajax({
        url: '/user/notice/getLatestNotices', // 修改为正确的URL
        type: 'GET',
        data: { limit: limit },
        dataType: 'json',
        success: function(response) {
            if (response.success) {
                var notices = response.data;
                var noticeHtml = '';
                notices.forEach(function (notice) {
                    var formattedDate = formatDate(notice.createTime);
                    noticeHtml += `<li><a href="#" class="notice-link" data-id="${notice.id}">${notice.title}</a><span class="notice-date">${formattedDate}</span></li>`;
                });
                $('#notices').html(noticeHtml);
            } else {
                alert('加载通知失败: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            console.error('加载通知失败:', error);
            alert('加载通知时出错，请稍后再试');
        }
    });
}

// 加载Inform列表（前5条）
function loadInforms(limit) {
    $.ajax({
        url: '/user/inform/getLatestInforms', // 修改为正确的URL
        type: 'GET',
        data: { limit: limit },
        dataType: 'json',
        success: function(response) {
            if (response.success) {
                var informs = response.data;
                var informHtml = '';
                informs.forEach(function (inform) {
                    var formattedDate = formatDate(inform.createTime);
                    informHtml += `<li><a href="#" class="inform-link" data-id="${inform.id}">${inform.title}</a><span class="inform-date">${formattedDate}</span></li>`;
                });
                $('#informs').html(informHtml);
            } else {
                alert('加载Inform失败: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            console.error('加载Inform失败:', error);
            alert('加载Inform时出错，请稍后再试');
        }
    });
}

// 显示通知详情
function showNoticeDetail(id) {
    $.ajax({
        url: '/user/notice/getNoticeById',
        type: 'GET',
        data: { id: id },
        dataType: 'json',
        success: function(response) {
            if (response.success) {
                $('#noticeModalLabel').text(response.data.title);
                $('#noticeDetail').html(`
                    <p>${response.data.content}</p>
                    <p><strong>创建时间：</strong> ${formatDate(response.data.createTime)}</p>
                `);
                $('#noticeModal').modal('show'); // 弹出通知详情弹框
            } else {
                alert('获取通知详情失败: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            console.error('获取通知详情失败:', error);
            alert('获取通知详情时出错，请稍后再试');
        }
    });
}

// 显示Inform详情
function showInformDetail(id) {
    $.ajax({
        url: '/user/inform/getInformById',
        type: 'GET',
        data: { id: id },
        dataType: 'json',
        success: function(response) {
            if (response.success) {
                $('#informModalLabel').text(response.data.title);
                $('#informDetail').html(`
                    <p>${response.data.content}</p>
                    <p><strong>创建时间：</strong> ${formatDate(response.data.createTime)}</p>
                `);
                $('#informModal').modal('show'); // 弹出Inform详情弹框
            } else {
                alert('获取Inform详情失败: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            console.error('获取Inform详情失败:', error);
            alert('获取Inform详情时出错，请稍后再试');
        }
    });
}

// 格式化时间（YYYY-MM-DD）
function formatDate(dateString) {
    var date = new Date(dateString);
    var year = date.getFullYear();
    var month = String(date.getMonth() + 1).padStart(2, '0');
    var day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}
