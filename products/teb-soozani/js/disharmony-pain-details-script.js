let treatmentsList = [];
let selectedIndex = -1;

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
            console.log(typeof treatmentsList);
            console.log(treatmentsList);
        },
        fail: function (error) {
            alert(error);
        }
    })
}

function saveNew(type, painId) {

    let nameFa = $("#edtTitleFa").val();
    let nameEn = $("#edtTitleEn").val();
    let publicSignsFa = $("#edtPublicSignsFa").val();
    let publicSignsEn = $("#edtPublicSignsEn").val();
    let specificSignsFa = $("#edtSpecificSignsFa").val();
    let specificSignsEn = $("#edtSpecificSignsEn").val();

    if (nameFa === '' || publicSignsFa === '' || publicSignsEn === ''
        || publicSignsFa === '' || publicSignsEn === '') {
        alert('وارد کردن تمام مقادیر اجباری است');
    } else {
        if (confirm("از ذخیره اطلاعات مطمئن هستید؟")) {

            $('#progressContainer').css('display', 'block');
            $('.alpha').css('display', 'block');


            $('#progress').css('background-color', '#388E3C');

            let postData = {
                'nameFa': nameFa,
                'nameEn': nameEn,
                'publicSignsEn': publicSignsEn,
                'publicSignsFa': publicSignsFa,
                'specificSignsEn': specificSignsEn,
                'specificSignsFa': specificSignsFa,
                'treatment': treatmentsList
            };
            if (type === 'new') {
                $.ajax({
                    url: '../disharmony/insertNewPain',
                    data: {
                        data: JSON.stringify(postData)
                    },
                    type: 'post',
                    success: function (data) {
                        $('#progressContainer').css('display', 'none');
                        $('#progress').css('background-color', 'darkslateblue');
                        $('.alpha').css('display', 'none');

                        if (data !== '1')
                            alert(data);
                        else
                            alert('با موفقیت انجام شد');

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
                    url: '../disharmony/updatePain',
                    data: {
                        id: painId,
                        data: JSON.stringify(postData)
                    },
                    type: 'post',
                    success: function (data) {
                        $('#progressContainer').css('display', 'none');
                        $('#progress').css('background-color', 'darkslateblue');
                        $('.alpha').css('display', 'none');

                        if (data === '1')
                            alert('با موفقیت انجام شد');
                        else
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


function addItemToUl(item) {
    let imagesUrl = JSON.parse(item['imageUrls']);
    let index = $('ul').children().length;

    let li = '';
    li += '<li id="item' + index + '">';
    li += '<p>' + item['title'] + '</p>';
    li += '<div style="position:relative;">';
    li += '  <img class="img-treatment-item" id="itemImg0" src="' + imagesUrl[0] + '">';
    li += '  <img class="img-treatment-item" id="itemImg1" src="' + imagesUrl[1] + '">';
    li += '  <img class="img-treatment-item" id="itemImg2" src="' + imagesUrl[2] + '">';
    li += '  <br><br>';
    li += '  <button class="btn-remove-treatment" id="btnRemoveTreatment" onclick="removeTreatment(this)">حذف</button>';
    li += '</div>';
    li += '</li>';

    $('ul').append(li);
}

function loadTreatments(type, painId) {
    if (type === 'view') {
        $.ajax({
            url: '../disharmony/returnTreatment',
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

function deletePain(painId) {
    if (painId !== undefined && painId !== '') {
        if (confirm('از حذف این مورد اطمینان دارید؟')) {
            $('.alpha').css('display', 'block');
            $.ajax(
                {
                    url: '../disharmony/deletePain',
                    type: 'post',
                    data: {
                        data: painId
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
