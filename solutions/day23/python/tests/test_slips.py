def test_stamps_a_dispatch_slip(post_office):
    post_office.post("register", "lookup", "--name", "Mia Rossi", "--town", "Snowdale")

    assert post_office.post(
        "slip", "stamp", "--child", "Mia Rossi", "--town", "Snowdale", "--gift", "Puzzle", "--workshop", "wood-shop"
    ) == 0

    slip = post_office.in_run("slips/mia-rossi-snowdale.txt").read_text(encoding="utf-8")
    assert "gift=puzzle" in slip
    assert "workshop=wood-shop" in slip
    assert "12 snow-coins" in post_office.out
