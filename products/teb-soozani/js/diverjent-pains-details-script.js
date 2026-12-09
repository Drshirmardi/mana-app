let formData;
let imageChanged = false;
let selectedIndex = -1;

function saveNew(type, id) {

    let nameFa = $('#edtNameFa').val();
    let nameEn = $('#edtNameEn').val();
    let diverjentId = $('#slcTreatment').find(":selected").text();
    let price = $('#edtPrice').val();
    let sku = $('#edtSku').val();
    let isPremium = !$('#chk-free').is(":checked");

    if (nameFa === '' || nameEn === '') {
        alert('وارد کردن نام فارسی و نام انگلیسی اجبار است')
    } else if ((price !== '' && !isPremium) || (sku !== '' && !isPremium)) {
        alert('درصورتیکه این آیتم را رایگان انتخاب کنید نمیتوانید برای آن قیمت یا sku تعیین کنید')
    } else if (isPremium && (price === '' || sku === '')) {
        alert('اگر آیتم را غیر رایگان انتخاب کنید باید حتما مقدار sku و قیمت را برای آن وارد کنید')
    } else {

        if (isPremium)
            isPremium = 1;
        else
            isPremium = 0;

        //دریافت تایید از کاربر
        if (confirm("از ذخیره اطلاعات مطمئن هستید؟")) {
            if (type === 'new') {

                $('.alpha').css('display', 'block');

                $.ajax({
                    url: '../diverjentPain/upload',
                    type: 'post',
                    data: formData,
                    contentType: false,
                    processData: false,
                    success: function (response) {

                        if (response !== 0) {

                            if (formData !== undefined)
                                var arr = {
                                    "nameFa": nameFa,
                                    "nameEn": nameEn,
                                    "diverjentId": diverjentId,
                                    "price": price,
                                    "sku": sku,
                                    "isPremium": isPremium,
                                    "image": "https://mana-app.ir/products/teb-soozani/" + response
                                };
                            else
                                var arr = {
                                    "nameFa": nameFa,
                                    "nameEn": nameEn,
                                    "diverjentId": diverjentId,
                                    "price": price,
                                    "sku": sku,
                                    "isPremium": isPremium,
                                    "image": ""
                                };
                            var postData = JSON.stringify(arr);

                            $.ajax({
                                data: {
                                    data: postData
                                },
                                type: 'post',
                                url: '../diverjentPain/insertNew',
                                success: function (data) {
                                    if (data === '1') {
                                        window.location.replace('./diverjentPains?type=view&method=3');
                                    } else {
                                        alert("خطایی رخ داده :\n" + data)
                                    }
                                    $('.alpha').css('display', 'none');
                                },
                                fail: function (error) {
                                    $('.alpha').css('display', 'none');
                                    alert(error)
                                }
                            })

                        } else {
                            $('.alpha').css('display', 'none');
                            alert('file not uploaded');
                        }
                    },
                });

            } else if (type === 'view') {

                $('.alpha').css('display', 'block');

                if (formData != null) {
                    $.ajax({
                        url: '../diverjentPain/upload',
                        type: 'post',
                        data: formData,
                        contentType: false,
                        processData: false,
                        success: function (response) {
                            let arr;
                            if (imageChanged)
                                arr = {
                                    "id": id,
                                    "nameFa": nameFa,
                                    "nameEn": nameEn,
                                    "diverjentId": diverjentId,
                                    "price": price,
                                    "sku": sku,
                                    "isPremium": isPremium,
                                    "image": "https://mana-app.ir/products/teb-soozani/" + response
                                };
                            else
                                arr = {
                                    "id": id,
                                    "nameFa": nameFa,
                                    "nameEn": nameEn,
                                    "diverjentId": diverjentId,
                                    "price": price,
                                    "sku": sku,
                                    "isPremium": isPremium,
                                    "image": ""
                                };
                            let postData = JSON.stringify(arr);
                            $.ajax({
                                url: '../diverjentPain/update',
                                type: 'post',
                                data: {
                                    data: postData
                                },
                                success: function (data) {
                                    $('.alpha').css('display', 'none');
                                    if (data === '1')
                                        alert('اطلاعات با موفقیت تغییر یافتند')
                                },
                                fail: function (err) {
                                    $('.alpha').css('display', 'none');
                                    alert("خطایی رخ داده : " + err)
                                }
                            });
                        }
                    })
                } else {
                    let arr = {
                        "id": id,
                        "nameFa": nameFa,
                        "nameEn": nameEn,
                        "diverjentId": diverjentId,
                        "price": price,
                        "sku": sku,
                        "isPremium": isPremium,
                        "image": ""
                    };
                    let postData = JSON.stringify(arr);
                    $.ajax({
                        url: '../diverjentPain/update',
                        type: 'post',
                        data: {
                            data: postData
                        },
                        success: function (data) {
                            $('.alpha').css('display', 'none');
                            if (data === '1')
                                alert('اطلاعات با موفقیت تغییر یافتند')
                        },
                        fail: function (err) {
                            $('.alpha').css('display', 'none');
                            alert("خطایی رخ داده : " + err)
                        }
                    });
                }
            }
        }
    }

}

function deletePain(id) {
    if (id !== undefined && id !== '') {
        if (confirm('از حذف این مورد اطمینان دارید؟')) {
            $('.alpha').css('display', 'block');
            $.ajax(
                {
                    url: '../diverjentPain/delete',
                    type: 'post',
                    data: {
                        data: id
                    },
                    success: function (data) {
                        $('.alpha').css('display', 'none');
                        if (data === '1')
                            alert('با موفقیت انجام شد');
                        else
                            alert(data);
                        history.back();
                    },
                    fail: function (err) {
                        $('.alpha').css('display', 'none');
                        alert('خطا : \n' + err)
                    }
                })
        }
    }
}

function previewImage() {
    let fReader = new FileReader();
    formData = new FormData();
    let file = document.getElementById("file-plus").files[0];
    fReader.readAsDataURL(file);
    fReader.onload = function (ofEvent) {
        document.getElementById("img-plus").style.display = "inline-block";
        document.getElementById("img-plus").style.backgroundImage = "url(" + ofEvent.target.result + ")";
    };

    formData.append('file', file);

    imageChanged = true;
}

function onLoad() {

    //set container size
    let height = $('.div-third').height();
    let bodyHeight = $('body').height() / 4.8;
    $('#div-dash-container').css('height', height + bodyHeight)
}