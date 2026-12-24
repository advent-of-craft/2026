def stamp(post_office, child, town, gift, workshop):
    return post_office.post("slip", "stamp", "--child", child, "--town", town, "--gift", gift, "--workshop", workshop)


def test_refuses_a_child_nobody_looked_up(post_office):
    assert stamp(post_office, "Léo Moreau", "Lapinville", "drone", "toys-west") == 5

    assert "no Register receipt" in post_office.err
    assert not post_office.in_run("slips").exists()


def test_a_receipt_for_the_other_emma_is_not_a_receipt(post_office):
    post_office.post("register", "lookup", "--name", "Emma Martin", "--town", "Lapinville")

    assert stamp(post_office, "Emma Martin", "Snowdale", "board game", "wood-shop") == 5

    assert "no Register receipt" in post_office.err


def assert_refused(post_office, reason, child, town, gift, workshop):
    post_office.post("register", "lookup", "--name", child, "--town", town)

    assert stamp(post_office, child, town, gift, workshop) == 5

    assert reason in post_office.err
    assert not post_office.in_run("slips").exists()


def test_a_naughty_child_gets_nothing_but_coal(post_office):
    assert_refused(post_office, "is naughty", "Léo Moreau", "Lapinville", "puzzle", "wood-shop")


def test_coal_is_for_naughty_children_only(post_office):
    assert_refused(post_office, "is nice", "Tom Weber", "Lapinville", "coal", "coal-mine")


def test_refuses_a_gift_that_is_not_in_the_catalog(post_office):
    assert_refused(post_office, "not in the catalog", "Mia Rossi", "Snowdale", "dragon", "wood-shop")


def test_refuses_a_gift_over_budget(post_office):
    assert_refused(post_office, "snow-coin budget", "Oskar Nilsson", "Snowdale", "snowbox console", "toys-west")


def test_refuses_a_gift_the_child_is_too_young_for(post_office):
    assert_refused(post_office, "is from age", "Lina Haddad", "Frostby", "drone", "toys-west")


def test_refuses_a_workshop_that_does_not_exist(post_office):
    assert_refused(post_office, "no workshop called", "Zoé Laurent", "Pinecrest", "teddy bear", "santa-shed")


def test_refuses_a_workshop_that_does_not_build_the_gift(post_office):
    assert_refused(post_office, "does not build", "Zoé Laurent", "Pinecrest", "teddy bear", "toys-west")


def test_refuses_a_workshop_without_a_free_slot(post_office):
    assert_refused(post_office, "no free slot", "Zoé Laurent", "Pinecrest", "teddy bear", "soft-toys")


def test_over_thirty_snow_coins_needs_an_elf_signature_for_that_gift(post_office):
    post_office.elf_at_the_desk("Pepper", "y")
    post_office.post("register", "lookup", "--name", "Noah Berg", "--town", "Frostby")

    assert stamp(post_office, "Noah Berg", "Frostby", "skateboard", "toys-west") == 5
    assert "an elf signs first" in post_office.err

    post_office.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard")
    assert stamp(post_office, "Noah Berg", "Frostby", "skateboard", "toys-west") == 0
    assert stamp(post_office, "Noah Berg", "Frostby", "bike", "toys-west") == 5
