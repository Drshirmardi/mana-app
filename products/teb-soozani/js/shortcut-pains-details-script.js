let formData;
let imageChanged = false;
let masterPoint = Object;
let copplePoint = Object;
let activingPoint = Object;
let attachmentPoints = [];
let treatment = null;


function deletePain(id) {
    if (id !== undefined && id !== '') {
        if (confirm('از حذف این مورد اطمینان دارید؟')) {
            $('.alpha').css('display', 'block');
            $.ajax(
                {
                    url: '../shortcutPain/delete',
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

function showOneItem(data, container) {
    $(container).empty();
    let item = '';
    item += '<p>' + data.title + '</p>';
    item += '          <div>';
    item += '            <img class="img-treatment-item" id="itemImg0" src="' + JSON.parse(data.imageUrls)[0] + '">';
    item += '            <img class="img-treatment-item" id="itemImg1" src="' + JSON.parse(data.imageUrls)[1] + '">';
    item += '            <img class="img-treatment-item" id="itemImg2" src="' + JSON.parse(data.imageUrls)[2] + '">';
    item += '          </div>';

    $(container).append(item);
}

function masterChange(value) {

    $.ajax({
        url: '../treatment/findByTitle',
        type: 'post',
        data: {
            data: value.value
        },
        success: function (data) {
            masterPoint = JSON.parse(data);
            $('#divItemMaster').css('display', 'inline-block');
            showOneItem(JSON.parse(data), '#divItemMaster');
        },
        fail: function (error) {
            alert(error);
        }
    })
}

function coppleChange(value) {

    $.ajax({
        url: '../treatment/findByTitle',
        type: 'post',
        data: {
            data: value.value
        },
        success: function (data) {
            copplePoint = JSON.parse(data);
            $('#divItemCopple').css('display', 'inline-block');
            showOneItem(JSON.parse(data), '#divItemCopple');
        },
        fail: function (error) {
            alert(error);
        }
    })
}

function activingChange(value) {

    $.ajax({
        url: '../treatment/findByTitle',
        type: 'post',
        data: {
            data: value.value
        },
        success: function (data) {
            activingPoint = JSON.parse(data);
            $('#divItemActiving').css('display', 'inline-block');
            showOneItem(JSON.parse(data), '#divItemActiving');
        },
        fail: function (error) {
            alert(error);
        }
    })
}

function addAttachmentPoint() {
    let title = $('#selectAttachment').find(':selected').text();

    $.ajax({
        url: '../treatment/findByTitle',
        type: 'post',
        data: {
            data: title
        },
        success: function (data) {
            addItemToUl(JSON.parse(data), '#ulAttachmentPoint');
            attachmentPoints.push(JSON.parse(data));
        },
        fail: function (error) {
            alert(error);
        }
    })
}

function addItemToUl(item, ulId) {
    let imagesUrl = JSON.parse(item['imageUrls']);

    let li = '';
    li += '<li>';
    li += '<p>' + item['title'] + '</p>';
    li += '<div style="position: relative;">';
    li += '  <img class="img-treatment-item" id="itemImg0" src="' + imagesUrl[0] + '">';
    li += '  <img class="img-treatment-item" id="itemImg1" src="' + imagesUrl[1] + '">';
    li += '  <img class="img-treatment-item" id="itemImg2" src="' + imagesUrl[2] + '">';
    li += '  <br><br>';
    li += '  <button class="btn-remove-treatment" id="btnRemoveTreatment" onclick="removeTreatment(this)">حذف</button>';
    li += '</div>';
    li += '</li>';

    $(ulId).append(li);
}

function loadPoints(type, shortcutId) {
    if (type === 'view') {
        $.ajax({
            url: '../shortcutExtra/findById',
            type: 'post',
            data: {
                data: shortcutId
            },
            success: function (data) {
                data = JSON.parse(data);

                masterPoint = JSON.parse(data['masterPoint']);
                copplePoint = JSON.parse(data['copplePoint']);
                activingPoint = JSON.parse(data['activing']);
                attachmentPoints = JSON.parse(data['attachmentPoint']);

                $('#selectMaster').val(masterPoint.title);
                $('#selectCopple').val(copplePoint.title);
                $('#selectActiving').val(activingPoint.title);

                treatment = data;
                $('#slcTreatment').val(data.nameFa);
            },
            error: function (error) {
                alert('error : ' + error);
            }
        })
    }
}

function saveShortcutExtra(type, id) {

    let nameFa = $('#edtSENameFa').val();
    let nameEn = $('#edtSENameEn').val();

    if (nameFa === '' || nameEn === '') {
        alert('وارد کردن نام فارسی و نام انگلیسی اجبار است')
    } else {

        //دریافت تایید از کاربر
        if (confirm("از ذخیره اطلاعات مطمئن هستید؟")) {
            if (type === 'new') {

                $('.alpha').css('display', 'block');

                var arr = {
                    "nameFa": nameFa,
                    "nameEn": nameEn,
                    "masterPoint": masterPoint,
                    "copplePoint": copplePoint,
                    "activing": activingPoint,
                    "attachmentPoint": JSON.stringify(attachmentPoints)
                };
                var postData = JSON.stringify(arr);

                $.ajax({
                    data: {
                        data: postData
                    },
                    type: 'post',
                    url: '../shortcutExtra/insertNew',
                    success: function (data) {
                        if (data === '1') {
                            window.location.replace('./shortcutPains?type=view&method=4');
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

            } else if (type === 'view') {

                $('.alpha').css('display', 'block');

                let arr;
                arr = {
                    "id": id,
                    "nameFa": nameFa,
                    "nameEn": nameEn,
                    "masterPoint": masterPoint,
                    "copplePoint": copplePoint,
                    "activing": activingPoint,
                    "attachmentPoint": JSON.stringify(attachmentPoints),
                };
                let postData = JSON.stringify(arr);
                $.ajax({
                    url: '../shortcutExtra/update',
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

function savePain(type, id) {

    if ($('#slcTreatment').find(":selected").text() === 'انتخاب کنید') {
        alert('روش درمان را انتخاب کنید')
    } else {
        let nameFa = $('#edtNameFa').val();
        let nameEn = $('#edtNameEn').val();
        let diverjentId = treatment.id;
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
                        url: '../shortcutPain/upload',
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
                                        "shortcutId": diverjentId,
                                        "price": price,
                                        "sku": sku,
                                        "isPremium": isPremium,
                                        "image": "https://mana-app.ir/products/teb-soozani/" + response
                                    };
                                else
                                    var arr = {
                                        "nameFa": nameFa,
                                        "nameEn": nameEn,
                                        "shortcutId": diverjentId,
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
                                    url: '../shortcutPain/insertNew',
                                    success: function (data) {
                                        if (data === '1') {
                                            window.location.replace('./shortcutPains?type=view&method=3');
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
                            url: '../shortcutPain/upload',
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
                                        "shortcutId": diverjentId,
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
                                        "shortcutId": diverjentId,
                                        "price": price,
                                        "sku": sku,
                                        "isPremium": isPremium,
                                        "image": ""
                                    };
                                let postData = JSON.stringify(arr);
                                $.ajax({
                                    url: '../shortcutPain/update',
                                    type: 'post',
                                    data: {
                                        data: postData
                                    },
                                    success: function (data) {
                                        $('.alpha').css('display', 'none');
                                        if (data === '1') {
                                            alert('اطلاعات با موفقیت تغییر یافتند');
                                        }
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
                            "shortcutId": diverjentId,
                            "price": price,
                            "sku": sku,
                            "isPremium": isPremium,
                            "image": ""
                        };
                        let postData = JSON.stringify(arr);
                        $.ajax({
                            url: '../shortcutPain/update',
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
}

function treatmentChange(item) {
    $.ajax({
        url: '../shortcutExtra/findByTitle',
        type: 'post',
        data: {
            data: item.value
        },
        success: function (response) {
            treatment = JSON.parse(response);
        },
        error: function (error) {
            alert(error);
        }
    })
}

function removeTreatment(element) {
    selectedIndex = $(element).parent('div').parent('li').index();
    console.log($(element).parent('div').parent('li').index());

    attachmentPoints.splice(selectedIndex, 1);
    removeItemFromUl();
}

function removeItemFromUl() {
    console.log(selectedIndex);
    $("ul li").eq(selectedIndex).remove();
}

function onLoad() {

    //set container size
    let height = $('.div-third').height();
    let bodyHeight = $('body').height() / 4.8;
    $('#div-dash-container').css('height', height + bodyHeight)

}