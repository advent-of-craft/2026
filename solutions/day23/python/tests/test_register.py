def test_finds_a_child_and_keeps_a_receipt(post_office):
    assert post_office.post("register", "lookup", "--name", "Mia Rossi", "--town", "Snowdale") == 0

    assert "Mia Rossi (Snowdale, 7): nice" in post_office.out
    assert post_office.in_run("receipts/mia-rossi-snowdale.txt").exists()


def test_names_can_be_typed_without_accents(post_office):
    assert post_office.post("register", "lookup", "--name", "zoe laurent", "--town", "pinecrest") == 0

    assert "Zoé Laurent (Pinecrest, 5)" in post_office.out


def test_an_unknown_child_has_no_receipt(post_office):
    assert post_office.post("register", "lookup", "--name", "Rudolph", "--town", "Snowdale") == 3

    assert "Not in the Register" in post_office.err
    assert not post_office.in_run("receipts").exists()


def test_a_shared_name_needs_a_town(post_office):
    assert post_office.post("register", "lookup", "--name", "Emma Martin") == 4

    assert "Lapinville" in post_office.err
    assert "Snowdale" in post_office.err
    assert not post_office.in_run("receipts").exists()
