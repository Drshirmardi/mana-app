function saveSettings() {
    $('.alpha').css('display', 'block');

    let price = $('#edtPrice').val();
    let sku = $('#edtSku').val();

    let postData = {"price": price, "sku": sku};
    $.ajax(
        {
            url: '../data/changeSetting',
            data: {
                data: postData
            },
            type: 'post',
            success: function (data) {
                $('.alpha').css('display', 'none');

                if (data === '1')
                    alert('تنظیمات با موفقیت اعمال شدند')
                else
                    alert("خطایی رخ داده")
            },
            fail: function (err) {
                $('.alpha').css('display', 'none');
                alert("خطایی رخ داده: \n" + err);
            }
        }
    )
}