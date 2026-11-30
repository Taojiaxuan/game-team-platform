<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- 公共页尾：关闭 <main>、弹窗/提示容器、mask 点击关闭、关闭文档 --%>
</main>

<div class="mask" id="mask">
    <div class="modal" id="modal"></div>
</div>

<div class="toast" id="toast"></div>

<script>
    (function () {
        var mask = document.getElementById('mask');
        if (mask) {
            mask.addEventListener('click', function (e) {
                if (e.target === mask) closeModal();
            });
        }
    })();
</script>
</body>
</html>
