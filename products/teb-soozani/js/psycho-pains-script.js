let formData = undefined;
let imageChanged = false;

function savePsychotype(type, catId) {

    let nameFa = $('#edtNameFa').val();
    let nameEn = $('#edtNameEn').val();
    let descFa = $('#edtDescFa').val();
    let descEn = $('#edtDescEn').val();
    let subjectiveFa = $('#edtSubFa').val();
    let subjectiveEn = $('#edtSubEn').val();
    let objectiveFa = $('#edtObjFa').val();
    let objectiveEn = $('#edtObjcEn').val();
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
                    url: '../psychoType/upload',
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
                                    "descriptionFa": descFa,
                                    "descriptionEn": descEn,
                                    "subjectiveFa": subjectiveFa,
                                    "subjectiveEn": subjectiveEn,
                                    "objectiveFa": objectiveFa,
                                    "objectiveEn": objectiveEn,
                                    "price": price,
                                    "sku": sku,
                                    "isPremium": isPremium,
                                    "image": "https://mana-app.ir/products/teb-soozani/" + response
                                };
                            else
                                var arr = {
                                    "nameFa": nameFa,
                                    "nameEn": nameEn,
                                    "descriptionFa": descFa,
                                    "descriptionEn": descEn,
                                    "subjectiveFa": subjectiveFa,
                                    "subjectiveEn": subjectiveEn,
                                    "objectiveFa": objectiveFa,
                                    "objectiveEn": objectiveEn,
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
                                url: '../psychoType/insertNewCat',
                                success: function (data) {
                                    $('.alpha').css('display', 'none');
                                    window.location.replace('./psychotypePains?type=view&catId=' + data)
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
                        url: '../psychoType/upload',
                        type: 'post',
                        data: formData,
                        contentType: false,
                        processData: false,
                        success: function (response) {
                            let arr;
                            if (imageChanged)
                                arr = {
                                    "catId": catId,
                                    "nameFa": nameFa,
                                    "nameEn": nameEn,
                                    "descriptionFa": descFa,
                                    "descriptionEn": descEn,
                                    "subjectiveFa": subjectiveFa,
                                    "subjectiveEn": subjectiveEn,
                                    "objectiveFa": objectiveFa,
                                    "objectiveEn": objectiveEn,
                                    "price": price,
                                    "sku": sku,
                                    "isPremium": isPremium,
                                    "image": "https://mana-app.ir/products/teb-soozani/" + response
                                };
                            else
                                arr = {
                                    "catId": catId,
                                    "nameFa": nameFa,
                                    "nameEn": nameEn,
                                    "descriptionFa": descFa,
                                    "descriptionEn": descEn,
                                    "subjectiveFa": subjectiveFa,
                                    "subjectiveEn": subjectiveEn,
                                    "objectiveFa": objectiveFa,
                                    "objectiveEn": objectiveEn,
                                    "price": price,
                                    "sku": sku,
                                    "isPremium": isPremium,
                                    "image": ""
                                };
                            let postData = JSON.stringify(arr);
                            $.ajax({
                                url: '../psychoType/update',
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
                    let arr;
                    if (imageChanged)
                        arr = {
                            "catId": catId,
                            "nameFa": nameFa,
                            "nameEn": nameEn,
                            "descriptionFa": descFa,
                            "descriptionEn": descEn,
                            "subjectiveFa": subjectiveFa,
                            "subjectiveEn": subjectiveEn,
                            "objectiveFa": objectiveFa,
                            "objectiveEn": objectiveEn,
                            "price": price,
                            "sku": sku,
                            "isPremium": isPremium,
                            "image": "https://mana-app.ir/products/teb-soozani/" + response
                        };
                    else
                        arr = {
                            "catId": catId,
                            "nameFa": nameFa,
                            "nameEn": nameEn,
                            "descriptionFa": descFa,
                            "descriptionEn": descEn,
                            "subjectiveFa": subjectiveFa,
                            "subjectiveEn": subjectiveEn,
                            "objectiveFa": objectiveFa,
                            "objectiveEn": objectiveEn,
                            "price": price,
                            "sku": sku,
                            "isPremium": isPremium,
                            "image": ""
                        };
                    let postData = JSON.stringify(arr);
                    $.ajax({
                        url: '../psychoType/update',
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


function deletePsychotype(catId) {
    if (catId === undefined) {
        alert('هیچ آیتمی برای حذف شدن وجود ندارد');
    } else if (confirm('از حذف این آیتم مطمئن هستید؟')) {

        $('.alpha').css('display', 'block');

        $.ajax({
                type: 'post',
                data: {
                    catId: catId
                },
                url: '../psychoType/deletePsychotype',
                success: function (data) {
                    $('.alpha').css('display', 'none');
                    location.replace('../admin-panel/methodForm');
                    history.back();
                },
                fail: function () {
                    alert('failed');
                }
            }
        )
    } else {
    }
}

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


function newPain(catId) {
    if (catId === undefined) {
        alert('ابتدا اطلاعات دسته بندی جدید را ذخیره کنید')
    } else {
        window.location.href = './psychoPainDetails?type=new&catId=' + catId
    }
}