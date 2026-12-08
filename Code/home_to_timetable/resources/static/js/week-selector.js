$(document).ready(function(){
    //hide both dropdown lists
    $('#s1, #s2').hide().prop('disabled', true);

    //check which semester is selected when page loads
    let selectedsemester=$('input[name="semester"]:checked').val();
    if(selectedsemester=='s1') {
        $('#s1').show().prop('disabled', false);
    }
    else if(selectedsemester=='s2') {
        $('#s2').show().prop('disabled', false);
    }

    //display the correct dropdown list
    $('input[name="semester"]').on('change', function(){
        $('#s1, #s2').hide().prop('disabled', true);

        if ($(this).val() == 's1') {
            $('#s1').show().prop('disabled', false);
        }
        else if ($(this).val() == 's2') {
            $('#s2').show().prop('disabled', false);
        }
    });
});