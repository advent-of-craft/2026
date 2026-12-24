def test_an_empty_morning_scores_zero(post_office):
    assert post_office.post("audit") == 1

    assert "Score: 0/10" in post_office.out


def test_the_gate_is_closed(post_office):
    post_office.post("audit")

    assert "Gate: closed" in post_office.out
    assert not post_office.in_run("slips").exists()


def test_a_slip_for_nobody_in_the_inbox_is_reported(post_office):
    post_office.post("register", "lookup", "--name", "Hugo Petit", "--town", "Frostby")
    post_office.post("slip", "stamp", "--child", "Hugo Petit", "--town", "Frostby", "--gift", "coal", "--workshop", "coal-mine")

    assert post_office.post("audit") == 1

    assert "1 slip(s) or pile entries match no letter at all." in post_office.out
