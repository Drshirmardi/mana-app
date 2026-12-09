let listPosition = 0;
let index = 0;
let enableClick = false;
let removeImages = false;
let treatmentsList = [];

function saveNew(type, catId, painId) {

    let titleFa = $("#edtTitleFa").val();
    let titleEn = $("#edtTitleEn").val();
    let treatmentFa = $("#edtTreatmentFa").val();
    let treatmentEn = $("#edtTreatmentEn").val();
    let descriptionFa = $("#edtDescFa").val();
    let descriptionEn = $("#edtDescEn").val();

    if (titleFa === '' || titleEn === '' || treatmentFa === '' || treatmentEn === ''
        || descriptionFa === '' || descriptionEn === '') {
        alert('وارد کردن تمام مقادیر اجباری است');
    } else {
        if (confirm("از ذخیره اطلاعات مطمئن هستید؟")) {
            index = $('ul').children().length;
            let imageTitles = [];
            var rowImgCounts = [index];
            var formData = new FormData();

            for (let i = 0; i < index; i++) {
                rowImgCounts[i] = 0;
            }

            $('.edt-image-title').each(function (i, obj) {
                imageTitles[i] = $(this).val();
            });

            for (let i = 0; i <= index; i++) {

                //calculate each row childes
                if ($('#imgAcu0-' + i).attr('src') !== undefined)
                    rowImgCounts[i]++;
                if ($('#imgAcu1-' + i).attr('src') !== undefined)
                    rowImgCounts[i]++;
                if ($('#imgAcu2-' + i).attr('src') !== undefined)
                    rowImgCounts[i]++;

            }

            console.log(rowImgCounts);

            $('input:file').each(function (i, obj) {
                if (this.files.length !== 0) {
                    formData.append('file_' + i, obj.files[0]);
                }

            });

            $('#progressContainer').css('display', 'block');
            $('.alpha').css('display', 'block');

            $.ajax({
                url: '../pain/uploadImages',
                data: formData,
                contentType: false,
                processData: false,
                type: 'post',
                cache: false,
                xhr: function () {
                    let myXhr = $.ajaxSettings.xhr();
                    if (myXhr.upload) {
                        myXhr.upload.addEventListener('progress', progress, false);
                    }
                    return myXhr;
                },
                success: function (data) {

                    $('#progress').css('background-color', '#388E3C');

                    data = JSON.parse(data);
                    let mainImageFiles = [index];
                    let k = 0;

                    for (let i = 0; i < index; i++) {
                        mainImageFiles[i] = data.slice(k, k + rowImgCounts[i]);
                        k = k + (rowImgCounts[i]);
                    }
                    console.log(rowImgCounts);
                    let postData = {
                        'catId': catId,
                        'titleFa': titleFa,
                        'titleEn': titleEn,
                        'treatmentFa': treatmentFa,
                        'treatmentEn': treatmentEn,
                        'descriptionFa': descriptionFa,
                        'descriptionEn': descriptionEn,
                        'treatment': JSON.stringify(treatmentsList),
                    };
                    if (type === 'new') {
                        $.ajax({
                            url: '../pain/insertNewPain',
                            data: {
                                data: postData
                            },
                            type: 'post',
                            success: function (data) {
                                $('#progressContainer').css('display', 'none');
                                $('#progress').css('background-color', 'darkslateblue');
                                $('.alpha').css('display', 'none');
                                alert(data);

                                doBack();
                            },
                            fail: function (err) {
                                $('#progressContainer').css('display', 'none');
                                $('#progress').css('background-color', 'darkslateblue');
                                $('.alpha').css('display', 'none');
                                alert(err);

                                doBack();
                            }
                        })
                    } else if (type === 'view') {
                        $.ajax({
                            url: '../pain/updatePain',
                            data: {
                                painId: painId,
                                data: postData,
                                removeImages: removeImages
                            },
                            type: 'post',
                            success: function (data) {
                                $('#progressContainer').css('display', 'none');
                                $('#progress').css('background-color', 'darkslateblue');
                                $('.alpha').css('display', 'none');

                                alert(data);
                            },
                            fail: function (err) {
                                $('#progressContainer').css('display', 'none');
                                $('#progress').css('background-color', 'darkslateblue');
                                $('.alpha').css('display', 'none');
                                alert(err);
                            }
                        })
                    }

                }, fail: function (err) {
                    $('#progressContainer').css('display', 'none');
                    $('#progress').css('background-color', 'darkslateblue');
                    $('.alpha').css('display', 'none');
                    alert("خطا\n" + err);
                }
            })

            function progress(e) {
                if (e.lengthComputable) {
                    let max = e.total;
                    let current = e.loaded;
                    let percentage = (current * 100) / max;

                    $('#progress').css('width', percentage + '%').attr('aria-valuenow', percentage)
                }
            }
        }
    }

}

function deletePain(painId) {
    if (confirm('از حذف این مورد اطمینان دارید؟')) {
        $('.alpha').css('display', 'block');
        $.ajax(
            {
                url: '../pain/deletePain',
                type: 'post',
                data: {
                    data: painId
                },
                success: function (data) {
                    $('.alpha').css('display', 'none');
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

function addImageInfo(type) {
    if ((type === 'view' && enableClick) || type === 'new') {
        let ul = $("#ul-image-info");
        index = $('ul').children().length;
        let li =
            '<li>\n' +
            '<div class="div-image-info" id="' + "divImageInfo" + index + '">\n' +
            '    <div class="edt-title" id="' + "edtImageTitle" + index + '"style="width: 93%">\n' +
            'عنوان : <input type="text" class="edt-image-title" />\n' +
            '    </div>\n' +
            '    <div class="div-image-container" id="divImageContainer0-' + index + '" style="height: auto;">\n' +
            '        <img class="img-acupuncture img-add-image" id="imgAcu0-' + index + '"/>\n' +
            '        <input type="file" class="lbl-remove-image" id="fileImage0-' + index + '" onchange="changeImage0()"/>\n' +
            '        <a class="lbl-remove-image" onclick="removeImage0(' + index + ')" style="display: none" id="link0-' + index + '" >حذف عکس</a>\n' +
            '    </div>\n' +
            '    <div class="div-image-container" id="divImageContainer1-' + index + '" style="height: auto;">\n' +
            '        <img class="img-acupuncture img-add-image" id="imgAcu1-' + index + '"/>\n' +
            '        <input type="file" class="lbl-remove-image" id="fileImage1-' + index + '" onchange="changeImage1()"/>\n' +
            '        <a class="lbl-remove-image" onclick="removeImage1(' + index + ')" style="display: none" id="link1-' + index + '" >حذف عکس</a>\n' +
            '    </div>\n' +
            '    <div class="div-image-container" id="divImageContainer2-' + index + '" style="height: auto;">\n' +
            '        <img class="img-acupuncture img-add-image"  id="imgAcu2-' + index + '"/>\n' +
            '        <input type="file" class="lbl-remove-image" id="fileImage2-' + index + '" onchange="changeImage2()"/>\n' +
            '        <a class="lbl-remove-image" onclick="removeImage2(' + index + ')" style="display: none" id="link2-' + index + '" >حذف عکس</a>\n' +
            '    </div>\n' +
            '</div>\n' +
            '</li>';

        ul.append(li);
    } else {
        alert('ابتدا روی دکمه ویرایش عکس ها کلیک کنید');
    }
}

function removeImage0(pos) {
    $('#imgAcu0-' + pos).removeAttr('src');
    $('#fileImage0-' + pos).val('');
    $('#fileImage0-' + pos).css('display', 'block');
    $('#link0-' + pos).css('display', 'none');
}

function removeImage1(pos) {
    $('#imgAcu1-' + pos).removeAttr('src');
    $('#fileImage1-' + pos).val('');
    $('#fileImage1-' + pos).css('display', 'block');
    $('#link1-' + pos).css('display', 'none');
}

function removeImage2(pos) {
    $('#imgAcu2-' + pos).removeAttr('src');
    $('#fileImage2-' + pos).val('');
    $('#fileImage2-' + pos).css('display', 'block');
    $('#link2-' + pos).css('display', 'none');
}

function changeImage0() {
    let fReader = new FileReader();
    let file = document.getElementById('fileImage0-' + listPosition).files[0];
    let imgAcu = document.getElementById('imgAcu0-' + listPosition);
    fReader.readAsDataURL(file);
    fReader.onload = function (ofEvent) {
        imgAcu.src = ofEvent.target.result;
        $('#fileImage0-' + listPosition).css('display', 'none');
        $('#link0-' + listPosition).css('display', 'block');
    };
}

function changeImage1() {
    let fReader = new FileReader();
    let file = document.getElementById('fileImage1-' + listPosition).files[0];
    let imgAcu = document.getElementById('imgAcu1-' + listPosition);
    fReader.readAsDataURL(file);
    fReader.onload = function (ofEvent) {
        imgAcu.src = ofEvent.target.result;
        $('#fileImage1-' + listPosition).css('display', 'none');
        $('#link1-' + listPosition).css('display', 'block');
    };
}

function changeImage2() {
    let fReader = new FileReader();
    let file = document.getElementById('fileImage2-' + listPosition).files[0];
    let imgAcu = document.getElementById('imgAcu2-' + listPosition);
    fReader.readAsDataURL(file);
    fReader.onload = function (ofEvent) {
        imgAcu.src = ofEvent.target.result;
        $('#fileImage2-' + listPosition).css('display', 'none');
        $('#link2-' + listPosition).css('display', 'block');
    };
}

window.onload = function () {
    //to get position of list item :
    document.getElementById("ul-image-info").addEventListener('click', function (e) {
        let li = e.target.closest('li');
        let nodes = Array.from(li.closest('ul').children);
        listPosition = nodes.indexOf(li);
    });
};

function editImages() {
    if (confirm('با پذیرفتن این گزینه عکس هایی که قبلا برای این آیتم انتخاب کرده اید حذف و باید مجدد آن ها را انتخاب کنید\nآیا قبول می کنید؟')) {
        removeImages = true;
        $('ul').empty();
        $('input:file').removeAttr('disabled');
        enableClick = true
    }
}


function onLoadPage(type) {
    //set container size
    let height = $('.div-third').height();
    let bodyHeight = $('body').height() / 4.8;
    console.log(height);
    $('#div-dash-container').css('height', height + bodyHeight)
}

function addTreatment() {
    let title = $('#selectImage').find(':selected').text();

    $.ajax({
        url: '../treatment/findByTitle',
        type: 'post',
        data: {
            data: title
        },
        success: function (data) {
            addItemToUl(JSON.parse(data));
            treatmentsList.push(JSON.parse(data));
            console.log(treatmentsList);
        },
        fail: function (error) {
            alert(error);
        }
    })
}

function addItemToUl(item) {
    let imagesUrl = JSON.parse(item['imageUrls']);
    let index = $('ul').children().length;

    let li = '';
    li += '<li id="item' + index + '">';
    li += '<p style="margin: 0">' + item['title'] + '</p>';
    li += '<div style="position:relative;">';
    li += '  <img class="img-treatment-item" id="itemImg0" src="' + imagesUrl[0] + '">';
    li += '  <img class="img-treatment-item" id="itemImg1" src="' + imagesUrl[1] + '">';
    li += '  <img class="img-treatment-item" id="itemImg2" src="' + imagesUrl[2] + '">';
    li += '  <button class="btn-remove-treatment" id="btnRemoveTreatment" onclick="removeTreatment(this)">';
    li += 'حذف';
    li += '  </button>';
    li += '</div>';
    li += '</li>';

    $('ul').append(li);
}

function removeTreatment(element) {
    selectedIndex = $(element).parent('div').parent('li').index();
    console.log($(element).parent('div').parent('li').index());

    treatmentsList.splice(selectedIndex, 1);
    removeItemFromUl();
}

function removeItemFromUl() {
    console.log(selectedIndex);
    $("ul li").eq(selectedIndex).remove();
}


function loadTreatments(type, painId) {
    if (type === 'view') {
        $.ajax({
            url: '../pain/returnTreatment',
            type: 'post',
            data: {
                data: painId
            },
            success: function (data) {
                // treatmentsList = JSON.parse(data);
                data = JSON.parse(data);
                data = JSON.parse(data);
                data.forEach(function add(item) {
                    treatmentsList.push(item);
                });
            },
            error: function (error) {
                alert(error)
            }
        })
    }


    //set container size
    let height = $('.div-third').height();
    let bodyHeight = $('body').height() / 4.8;
    $('#div-dash-container').css('height', height + bodyHeight)
}