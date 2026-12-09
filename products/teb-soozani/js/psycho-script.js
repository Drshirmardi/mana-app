let formData;
let imageChanged = false;

function saveMethod(type, methodId) {

    let nameFa = $('#edtNameFa').val();
    let nameEn = $('#edtNameEn').val();
    let guideFa = $('#edtGuideFa').val();
    let guideEn = $('#edtGuideEn').val();
    let moreDetailsFa = $('#edtMoreDetailsFa').val();
    let moreDetailsEn = $('#edtMoreDetailsEn').val();
    let price = $('#edtPrice').val();
    let sku = $('#edtSku').val();
    let isPremium = !$('#chk-free').is(":checked");

    if (nameFa === '' || nameEn === '' || guideFa === '' || guideEn === '') {
        alert('وارد کردن همه مقادیر اجباری است')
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
                    url: '../method/upload',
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
                                    "guideFa": guideFa,
                                    "guideEn": guideEn,
                                    "moreDetailsFa": moreDetailsFa,
                                    "moreDetailsEn": moreDetailsEn,
                                    "price": price,
                                    "sku": sku,
                                    "isPremium": isPremium,
                                    "image": "https://mana-app.ir/products/teb-soozani/" + response
                                };
                            else
                                var arr = {
                                    "nameFa": nameFa,
                                    "nameEn": nameEn,
                                    "guideFa": guideFa,
                                    "guideEn": guideEn,
                                    "moreDetailsFa": moreDetailsFa,
                                    "moreDetailsEn": moreDetailsEn,
                                    "price": price,
                                    "sku": sku,
                                    "isPremium": isPremium,
                                    "image": ""
                                };
                            let postData = JSON.stringify(arr);

                            $.ajax({
                                data: {
                                    data: postData
                                },
                                type: 'post',
                                url: '../method/insertNewMethod',
                                success: function (data) {
                                    $('.alpha').css('display', 'none');
                                    window.location.replace('./psychoTypes?type=view&method=' + data)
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
                $.ajax({
                    url: '../method/upload',
                    type: 'post',
                    data: formData,
                    contentType: false,
                    processData: false,
                    success: function (response) {
                        let arr;
                        if (imageChanged)
                            arr = {
                                "methodId": methodId,
                                "nameFa": nameFa,
                                "nameEn": nameEn,
                                "guideFa": guideFa,
                                "guideEn": guideEn,
                                "moreDetailsFa": moreDetailsFa,
                                "moreDetailsEn": moreDetailsEn,
                                "price": price,
                                "sku": sku,
                                "isPremium": isPremium,
                                "image": "https://mana-app.ir/products/teb-soozani/" + response
                            };
                        else
                            arr = {
                                "methodId": methodId,
                                "nameFa": nameFa,
                                "nameEn": nameEn,
                                "guideFa": guideFa,
                                "guideEn": guideEn,
                                "moreDetailsFa": moreDetailsFa,
                                "moreDetailsEn": moreDetailsEn,
                                "price": price,
                                "sku": sku,
                                "isPremium": isPremium,
                                "image": ""
                            };
                        let postData = JSON.stringify(arr);
                        $.ajax({
                            url: '../method/update',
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
            }
        }
    }
}

function deleteMethod(methodId) {
    if (methodId === undefined) {
        alert('هیچ آیتمی برای حذف شدن وجود ندارد');
    } else if (confirm('از حذف این آیتم مطمئن هستید؟')) {

        $('.alpha').css('display', 'block');

        $.ajax({
                type: 'post',
                data: {
                    method: methodId
                },
                url: '../method/deleteMethod',
                success: function (data) {
                    if (data == 1) {
                        location.replace('../admin-panel/methodForm');
                        history.back();
                    } else {
                        alert('خطایی رخ داده:\n' + data)
                    }
                    $('.alpha').css('display', 'none');
                },
                fail: function () {
                    alert('failed');
                }
            }
        )
    } else {
    }
}

window.onload = function () {
    let height = $('#div-dash-container').height() - 72;
    $('.div-guide-cats').css('height', height);
};

function previewImage() {
    var fReader = new FileReader();
    formData = new FormData();
    var file = document.getElementById("file-plus").files[0];
    fReader.readAsDataURL(file);
    fReader.onload = function (ofEvent) {
        document.getElementById("img-plus").style.display = "inline-block";
        document.getElementById("img-plus").style.backgroundImage = "url(" + ofEvent.target.result + ")";
    };

    formData.append('file', file);

    imageChanged = true;
}