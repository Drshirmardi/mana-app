let accessPoints = [];
let returnPoints = [];
let focusPoints = [];

function addFocusPoint() {
    let title = $('#selectFocus').find(':selected').text();

    $.ajax({
        url: '../treatment/findByTitle',
        type: 'post',
        data: {
            data: title
        },
        success: function (data) {
            addItemToUl(JSON.parse(data), '#ulFocusPoint');
            focusPoints.push(JSON.parse(data));
        },
        fail: function (error) {
            alert(error);
        }
    })
}

function addReturnPoint() {
    let title = $('#selectReturn').find(':selected').text();

    $.ajax({
        url: '../treatment/findByTitle',
        type: 'post',
        data: {
            data: title
        },
        success: function (data) {
            addItemToUl(JSON.parse(data), '#ulReturnPoint');
            returnPoints.push(JSON.parse(data));
        },
        fail: function (error) {
            alert(error);
        }
    })
}

function addAccessPoint() {
    let title = $('#selectAccess').find(':selected').text();

    $.ajax({
        url: '../treatment/findByTitle',
        type: 'post',
        data: {
            data: title
        },
        success: function (data) {
            addItemToUl(JSON.parse(data), '#ulAccessPoint');
            accessPoints.push(JSON.parse(data));
        },
        fail: function (error) {
            alert(error);
        }
    })
}

function addItemToUl(item, ulId) {
    let imagesUrl = JSON.parse(item['imageUrls']);

    let btnId = '';
    let removeFuncName = '';
    switch (ulId) {
        case '#ulFocusPoint':
            btnId = 'btnRemoveFocus';
            removeFuncName = 'removeFocus';
            break;

        case '#ulReturnPoint':
            btnId = 'btnRemoveReturn';
            removeFuncName = 'removeReturn';
            break;

        case '#ulAccessPoint':
            btnId = 'btnRemoveAccess';
            removeFuncName = 'removeAccess';
            break;
    }

    let li = '';
    li += '<li>';
    li += '<p>' + item['title'] + '</p>';
    li += '<div style="position:relative;">';
    li += '  <img class="img-treatment-item" id="itemImg0" src="' + imagesUrl[0] + '">';
    li += '  <img class="img-treatment-item" id="itemImg1" src="' + imagesUrl[1] + '">';
    li += '  <img class="img-treatment-item" id="itemImg2" src="' + imagesUrl[2] + '">';
    li += '  <br><br>';
    li += '  <button class="btn-remove-treatment" id="' + btnId + '" onclick="' + removeFuncName + '(this)">';
    li += 'حذف';
    li += '  </button>';
    li += '</div>';
    li += '</li>';

    $(ulId).append(li);
}

function removeFocus(element) {

    selectedIndex = $(element).parent('div').parent('li').index();

    focusPoints.splice(selectedIndex, 1);
    removeItemFromUl('#ulFocusPoint');
}

function removeReturn(element) {

    selectedIndex = $(element).parent('div').parent('li').index();

    returnPoints.splice(selectedIndex, 1);
    removeItemFromUl('#ulReturnPoint');
}

function removeAccess(element) {

    selectedIndex = $(element).parent('div').parent('li').index();

    accessPoints.splice(selectedIndex, 1);
    removeItemFromUl('#ulAccessPoint');
}

function removeItemFromUl(id) {
    $(id + " li").eq(selectedIndex).remove();
}

function saveDiverjent(type, diverjentId = '') {
    let diverjentName = $("#edtDiverjentName").val();
    let sourceFa = $("#edtSourceFa").val();
    let sourceEn = $("#edtSourceFa").val();

    if (diverjentName === '' || sourceFa === '' || sourceEn === '') {
        alert('وارد کردن تمام مقادیر اجباری است');
    } else {
        if (confirm("از ذخیره اطلاعات مطمئن هستید؟")) {

            $('#progressContainer').css('display', 'block');
            $('.alpha').css('display', 'block');


            $('#progress').css('background-color', '#388E3C');

            let postData = {
                'id': diverjentId,
                'diverjentName': diverjentName,
                'sourceFa': sourceFa,
                'sourceEn': sourceEn,
                'accessPoints': accessPoints,
                'returnPoints': returnPoints,
                'focusPoints': focusPoints
            };
            if (type === 'new') {
                $.ajax({
                    url: '../diverjent/insertNew',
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
                    url: '../diverjent/update',
                    data: {
                        data: JSON.stringify(postData)
                    },
                    type: 'post',
                    success: function (data) {
                        $('#progressContainer').css('display', 'none');
                        $('#progress').css('background-color', 'darkslateblue');
                        $('.alpha').css('display', 'none');

                        alert('با موفقیت انجام شد');
                        console.log(data)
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

function loadDiverjentByName(type, diverjentId) {
    if (type === 'view') {
        $.ajax({
            url: '../diverjent/findByName',
            type: 'post',
            data: {
                data: diverjentId
            },
            success: function (data) {
                data = JSON.parse(data);

                let focusPointsData = JSON.parse(data.focusPoint);
                let accessPointData = JSON.parse(data.accessPoint);
                let returnPointData = JSON.parse(data.returnPoint);

                focusPoints = focusPointsData;
                accessPoints = accessPointData;
                returnPoints = returnPointData;

            },
            fail: function (error) {
                alert(error);
            }
        })
    }
}

function setDiverjentSelector(diverjentId) {
    $('#slcTreatment option[value=' + diverjentId + ']').attr('selected', 'selected')
}