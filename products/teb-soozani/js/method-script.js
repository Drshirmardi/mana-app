
function publishContents() {
    $('.alpha').css('display', 'block');
    $.ajax({
        url: '../admin/publishContents',
        type: 'post',
        success: function (data) {
            $('.alpha').css('display', 'none');
            if (data === '1') {
                alert('محتوا منتشر شد. نسخهٔ آماده برای برنامه در اجرای بعدی کرون ساخته می‌شود.');
                location.reload(true);
            }
        },
        fail: function (err) {
            $('.alpha').css('display', 'none');
            alert("خطایی رخ داده :\n" + err);
        }
    })
}

function showSettings() {
    location.href = './settingsForm';
}

function showImageManager() {
    location.href = './imagesManagerForm';
}
